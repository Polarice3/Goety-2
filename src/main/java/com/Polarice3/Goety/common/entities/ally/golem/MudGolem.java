package com.Polarice3.Goety.common.entities.ally.golem;

import com.Polarice3.Goety.api.entities.IAnimated;
import com.Polarice3.Goety.api.entities.ally.illager.ILooter;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.entities.ai.IllagerChestGoal;
import com.Polarice3.Goety.common.entities.ai.IllagerStoreChestGoal;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.WaystoneItem;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

public class MudGolem extends RaiderGolemServant implements ILooter, IAnimated {
    private static final EntityDataAccessor<Integer> ANIM_STATE = SynchedEntityData.defineId(MudGolem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BONE_MEAL = SynchedEntityData.defineId(MudGolem.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HAT = SynchedEntityData.defineId(MudGolem.class, EntityDataSerializers.BOOLEAN);
    private final SimpleContainer inventory = new SimpleContainer(8);
    public static final int SUPPLY_LIMIT = 24;
    public static final int PLAIN_SEED_LIMIT = 64;
    private final Set<Item> nearbyCropSeeds = new HashSet<>();
    public static String IDLE = "idle";
    public static String PUNCH = "punch";
    public static String PLANT = "plant";
    public int attackTick;
    public int plantTick;
    @Nullable
    public BlockPos chestPos;
    public String chestDim = Level.OVERWORLD.location().toString();
    @Nullable
    public BlockPos dumpChestPos;
    public String dumpChestDim = Level.OVERWORLD.location().toString();
    public AnimationState idleAnimationState = new AnimationState();
    public AnimationState punchAnimationState = new AnimationState();
    public AnimationState plantAnimationState = new AnimationState();

    public MudGolem(EntityType<? extends Owned> type, Level worldIn) {
        super(type, worldIn);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new GolemHarvestGoal(this));
        this.goalSelector.addGoal(1, new GolemBonemealGoal(this));
        this.goalSelector.addGoal(2, new GolemPutLootChestGoal<>(this));
        this.goalSelector.addGoal(3, new GolemRestockChestGoal<>(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, true));
    }

    public void miscGoal() {
        this.goalSelector.addGoal(7, new ReturnToGuardPos<>(this, 0.6D, 2));
        this.goalSelector.addGoal(8, new RaiderWanderGoal<>(this, 0.6D){
            @Override
            public Vec3 randomBoundPos() {
                return this.summonedEntity.vec3BoundPos();
            }
        });
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 15.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 15.0F));
    }

    public static AttributeSupplier.Builder setCustomAttributes(){
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.MudGolemHealth.get())
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ARMOR, AttributesConfig.MudGolemArmor.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.MudGolemDamage.get())
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.MudGolemFollowRange.get())
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.25D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(ForgeMod.STEP_HEIGHT_ADDITION.get(), 1.0D);
    }

    public void setConfigurableAttributes(){
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.MudGolemHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.MudGolemArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE), AttributesConfig.MudGolemDamage.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FOLLOW_RANGE), AttributesConfig.MudGolemFollowRange.get());
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANIM_STATE, 0);
        this.entityData.define(BONE_MEAL, false);
        this.entityData.define(HAT, false);
    }

    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("HasHat", this.hasHat());
        this.saveLooterData(compound);
        this.writeInventoryToTag(compound);
    }

    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("HasHat")) {
            this.setHat(compound.getBoolean("HasHat"));
        }
        this.readLooterData(compound);
        this.readInventoryFromTag(compound);
    }

    @Override
    public boolean canTrample(BlockState state, BlockPos pos, float fallDistance) {
        return false;
    }

    public float getWalkTargetValue(BlockPos p_34516_, LevelReader p_34517_) {
        return isFarmland(p_34517_, p_34516_.below()) ? 10.0F : 0.0F;
    }

    public static boolean isFarmland(BlockGetter level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        return blockState.getBlock() instanceof FarmBlock || blockState.canSustainPlant(level, pos, Direction.UP, (net.minecraftforge.common.IPlantable) Blocks.WHEAT);
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource p_21239_) {
        return ModSounds.MUD_GOLEM_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MUD_GOLEM_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos p_20135_, BlockState p_20136_) {
        this.playSound(SoundEvents.MUD_STEP, 0.5F, 1.0F);
    }

    public void setAnimationState(int id) {
        this.entityData.set(ANIM_STATE, id);
    }

    public int getAnimationState(String animation) {
        if (Objects.equals(animation, PUNCH)){
            return 1;
        } else if (Objects.equals(animation, PLANT)){
            return 2;
        } else {
            return 0;
        }
    }

    public List<AnimationState> getAllAnimations(){
        List<AnimationState> animationStates = new ArrayList<>();
        animationStates.add(this.idleAnimationState);
        animationStates.add(this.punchAnimationState);
        animationStates.add(this.plantAnimationState);
        return animationStates;
    }

    public int getCurrentAnimation(){
        return this.entityData.get(ANIM_STATE);
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        if (ANIM_STATE.equals(accessor)) {
            if (this.level.isClientSide){
                switch (this.entityData.get(ANIM_STATE)){
                    case 0:
                        this.stopMostAnimation(this.idleAnimationState);
                        break;
                    case 1:
                        this.punchAnimationState.start(this.tickCount);
                        this.stopMostAnimation(this.punchAnimationState);
                        break;
                    case 2:
                        this.plantAnimationState.start(this.tickCount);
                        this.stopMostAnimation(this.plantAnimationState);
                        break;
                }
            }
        }
    }

    public boolean isMeleeAttacking() {
        return this.attackTick > 0;
    }

    public boolean isPlanting() {
        return this.plantTick > 0 || this.isCurrentAnimation(PLANT);
    }

    public void startPlantAnimation() {
        this.plantTick = 10;
        this.setAnimationState(PLANT);
    }

    public void setBoneMeal(boolean boneMeal) {
        this.entityData.set(BONE_MEAL, boneMeal);
    }

    public boolean isBoneMeal() {
        return this.entityData.get(BONE_MEAL);
    }

    public void setHat(boolean hat) {
        this.entityData.set(HAT, hat);
    }

    public boolean hasHat() {
        return this.entityData.get(HAT);
    }

    @Override
    public void tick() {
        super.tick();
        if (!net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.level(), this)) {
            Vec3i vec3i = this.getPickupReach();

            if (!this.level.isClientSide && this.getTrueOwner() != null && this.canPickUpLoot() && this.isAlive() && !this.dead) {
                for (ItemEntity itementity : this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(vec3i.getX(), vec3i.getY(), vec3i.getZ()))) {
                    if (!itementity.isRemoved() && !itementity.getItem().isEmpty() && !itementity.hasPickUpDelay() && this.wantsToPickUp(itementity.getItem())) {
                        this.pickUpItem(itementity);
                    }
                }
            }
        }
        if (this.level.isClientSide) {
            this.idleAnimationState.animateWhen(!this.walkAnimation.isMoving() && this.isCurrentAnimation(IDLE), this.tickCount);
        }
        if (this.isAlive()) {
            if (!this.level.isClientSide) {
                if (this.isMeleeAttacking()) {
                    --this.attackTick;
                } else if (this.isCurrentAnimation(PUNCH)) {
                    this.setAnimationState(IDLE);
                }
                if (this.plantTick > 0) {
                    --this.plantTick;
                } else if (this.isCurrentAnimation(PLANT)) {
                    this.setAnimationState(IDLE);
                }
                this.setBoneMeal(!this.itemsInInv(itemStack -> itemStack.is(Items.BONE_MEAL)).isEmpty());
            }
        }
    }

    @Override
    public void swing(InteractionHand p_21007_) {
        super.swing(p_21007_);
        if (!this.level.isClientSide) {
            this.attackTick = 10;
            this.setAnimationState(PUNCH);
        }
    }

    public SimpleContainer getInventory() {
        return this.inventory;
    }

    public SlotAccess getSlot(int p_149995_) {
        int i = p_149995_ - 300;
        return i >= 0 && i < this.inventory.getContainerSize() ? SlotAccess.forContainer(this.inventory, i) : super.getSlot(p_149995_);
    }

    protected void pickUpItem(ItemEntity p_35467_) {
        InventoryCarrier.pickUpItem(this, this, p_35467_);
    }

    @Override
    public boolean canPickUpLoot() {
        return true;
    }

    public boolean wantsToPickUp(ItemStack stack) {
        return (validSeed(stack) || stack.is(Tags.Items.CROPS)) && this.getInventory().canAddItem(stack);
    }

    public static boolean validSeed(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.is(Tags.Items.SEEDS) || stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof CropBlock;
    }

    public static int getSupplyLimit(ItemStack stack) {
        if (validSeed(stack) && !stack.is(Tags.Items.CROPS)) {
            return PLAIN_SEED_LIMIT;
        }
        return SUPPLY_LIMIT;
    }

    public static boolean isFarmSupply(ItemStack stack) {
        return validSeed(stack) || stack.is(Items.BONE_MEAL);
    }

    public boolean shouldDeposit(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (isFarmSupply(stack)) {
            return this.getInventory().countItem(stack.getItem()) > getSupplyLimit(stack);
        }
        return true;
    }

    public boolean hasFreeSlot() {
        SimpleContainer simplecontainer = this.getInventory();
        for (int i = 0; i < simplecontainer.getContainerSize(); ++i) {
            if (simplecontainer.getItem(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public boolean shouldEmptyInventory() {
        if (this.hasFreeSlot()) {
            return false;
        }
        if (this.itemsInInv(this::shouldDeposit).isEmpty()) {
            return false;
        }
        return this.hasFreeSlotIn(this.getDumpChestPos(), this.getDumpChestLevel())
                || this.hasFreeSlotIn(this.getChestPos(), this.getChestLevel());
    }

    private boolean hasFreeSlotIn(@Nullable BlockPos pos, ResourceKey<Level> dimension) {
        if (pos == null || dimension != this.level.dimension() || !this.level.isLoaded(pos)) {
            return false;
        }
        if (this.getBoundPos() != null && !this.isWithinGuard(pos)) {
            return false;
        }
        Container container = this.getContainerAt(pos);
        if (container == null) {
            return false;
        }
        for (int i = 0; i < container.getContainerSize(); ++i) {
            if (container.getItem(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    public Container getContainerAt(BlockPos pos) {
        BlockState blockState = this.level.getBlockState(pos);
        if (blockState.getBlock() instanceof ChestBlock chestBlock) {
            return ChestBlock.getContainer(chestBlock, blockState, this.level, pos, true);
        }
        return this.level.getBlockEntity(pos) instanceof Container container ? container : null;
    }

    public Set<Item> getNearbyCropSeeds() {
        return this.nearbyCropSeeds;
    }

    public Set<Item> getWantedSeedTypes() {
        Set<Item> set = new HashSet<>(this.nearbyCropSeeds);
        SimpleContainer simplecontainer = this.getInventory();
        for (int i = 0; i < simplecontainer.getContainerSize(); ++i) {
            ItemStack itemStack = simplecontainer.getItem(i);
            if (!itemStack.isEmpty() && validSeed(itemStack)) {
                set.add(itemStack.getItem());
            }
        }
        return set;
    }

    public boolean wantsFromChest(ItemStack stack) {
        if (stack.isEmpty() || !isFarmSupply(stack)) {
            return false;
        }
        if (validSeed(stack)) {
            Set<Item> wanted = this.getWantedSeedTypes();
            if (!wanted.isEmpty() && !wanted.contains(stack.getItem())) {
                return false;
            }
        }
        return this.getInventory().countItem(stack.getItem()) < getSupplyLimit(stack)
                && this.getInventory().canAddItem(stack.copyWithCount(1));
    }

    @Nullable
    public BlockPos getChestPos() {
        return this.chestPos;
    }

    public void setChestPos(@Nullable BlockPos chestPos) {
        this.chestPos = chestPos;
    }

    public String getChestDim() {
        return this.chestDim;
    }

    public void setChestDim(String string) {
        this.chestDim = string;
    }

    @Nullable
    public BlockPos getDumpChestPos() {
        return this.dumpChestPos;
    }

    public void setDumpChestPos(@Nullable BlockPos chestPos) {
        this.dumpChestPos = chestPos;
    }

    public String getDumpChestDim() {
        return this.dumpChestDim;
    }

    public void setDumpChestDim(String string) {
        this.dumpChestDim = string;
    }

    public List<ItemStack> itemsInInv(Predicate<ItemStack> predicate){
        List<ItemStack> list = new ArrayList<>();
        SimpleContainer simplecontainer = this.getInventory();
        int i = simplecontainer.getContainerSize();
        for (int j = 0; j < i; ++j) {
            ItemStack itemStack = simplecontainer.getItem(j);
            if (predicate.test(itemStack)){
                list.add(itemStack);
            }
        }
        return list;
    }

    @Override
    public @Nullable LivingEntity getMarked() {
        return null;
    }

    @Override
    public @Nullable BlockPos getRaidPos() {
        return null;
    }

    @Override
    public boolean isRaiding() {
        return false;
    }

    @Override
    public boolean isCapturing() {
        return false;
    }

    public boolean canCelebrate(){
        return false;
    }

    public boolean canJoinPatrol() {
        return false;
    }

    @Override
    public boolean canBeFollower() {
        return false;
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag) {
            if (entityIn instanceof LivingEntity livingEntity) {
                livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200));
            }
        }
        return flag;
    }

    protected void dropEquipment() {
        this.dropAllInventory();
    }

    protected void dropAllInventory() {
        for(int i = 0; i < this.getInventory().getContainerSize(); ++i) {
            ItemStack itemstack = this.getInventory().getItem(i);
            if (!itemstack.isEmpty()) {
                if (EnchantmentHelper.hasVanishingCurse(itemstack)) {
                    this.getInventory().removeItemNoUpdate(i);
                } else {
                    this.spawnAtLocation(itemstack);
                }
            }
        }
    }

    public InteractionResult mobInteract(Player pPlayer, InteractionHand p_230254_2_) {
        if (!this.level.isClientSide){
            ItemStack itemstack = pPlayer.getItemInHand(p_230254_2_);
            Item item = itemstack.getItem();
            if (this.getTrueOwner() != null && pPlayer == this.getTrueOwner()) {
                if (item == Items.MUD && this.getHealth() < this.getMaxHealth()) {
                    if (!pPlayer.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }
                    this.playSound(SoundEvents.HONEY_BLOCK_PLACE, 1.0F, 0.75F);
                    this.heal(2.0F);
                    if (this.level instanceof ServerLevel serverLevel) {
                        for (int i = 0; i < 7; ++i) {
                            double d0 = this.random.nextGaussian() * 0.02D;
                            double d1 = this.random.nextGaussian() * 0.02D;
                            double d2 = this.random.nextGaussian() * 0.02D;
                            serverLevel.sendParticles(ModParticleTypes.HEAL_EFFECT.get(), this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), 0, d0, d1, d2, 0.5F);
                        }
                    }
                    pPlayer.swing(p_230254_2_);
                    return InteractionResult.SUCCESS;
                } else if ((validSeed(itemstack) || itemstack.is(Items.BONE_MEAL)) && this.getInventory().canAddItem(itemstack)) {
                    this.getInventory().addItem(itemstack.copyWithCount(1));
                    if (!pPlayer.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }
                    this.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 1.0F);
                    if (this.level instanceof ServerLevel serverLevel) {
                        for (int i = 0; i < 7; ++i) {
                            double d0 = this.random.nextGaussian() * 0.02D;
                            double d1 = this.random.nextGaussian() * 0.02D;
                            double d2 = this.random.nextGaussian() * 0.02D;
                            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), 0, d0, d1, d2, 0.5F);
                        }
                    }
                    pPlayer.swing(p_230254_2_);
                    return InteractionResult.SUCCESS;
                } else if (itemstack.is(Items.HAY_BLOCK) && !this.hasHat()) {
                    this.setHat(true);
                    if (!pPlayer.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }
                    this.playSound(SoundEvents.BONE_MEAL_USE, 1.0F, 1.0F);
                    if (this.level instanceof ServerLevel serverLevel) {
                        for (int i = 0; i < 7; ++i) {
                            double d0 = this.random.nextGaussian() * 0.02D;
                            double d1 = this.random.nextGaussian() * 0.02D;
                            double d2 = this.random.nextGaussian() * 0.02D;
                            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), 0, d0, d1, d2, 0.5F);
                        }
                    }
                    pPlayer.swing(p_230254_2_);
                    return InteractionResult.SUCCESS;
                } else if (itemstack.canPerformAction(ToolActions.SHEARS_CARVE) && this.hasHat()) {
                    this.setHat(false);
                    ItemHelper.hurtAndBreak(itemstack, 1, pPlayer);
                    this.gameEvent(GameEvent.SHEAR, pPlayer);
                    this.playSound(SoundEvents.SNOW_GOLEM_SHEAR, 1.0F, 1.0F);
                    this.spawnAtLocation(Items.HAY_BLOCK);
                    pPlayer.swing(p_230254_2_);
                    return InteractionResult.SUCCESS;
                } else if (pPlayer.getMainHandItem().is(ModItems.WAYSTONE.get())) {
                    if (WaystoneItem.isSameDimension(this, pPlayer.getMainHandItem())) {
                        if (WaystoneItem.getBlockEntity(pPlayer.getMainHandItem(), this.level) instanceof ChestBlockEntity chestBlock && chestBlock.canOpen(pPlayer)) {
                            if (!this.level.isClientSide) {
                                BlockPos blockPos = WaystoneItem.getBlockPos(pPlayer.getMainHandItem());
                                if (blockPos != null) {
                                    this.playSound(SoundEvents.ARROW_HIT_PLAYER, 1.0F, 0.45F);
                                    if (this.level instanceof ServerLevel serverLevel) {
                                        for (int i = 0; i < 7; ++i) {
                                            double d0 = this.random.nextGaussian() * 0.02D;
                                            double d1 = this.random.nextGaussian() * 0.02D;
                                            double d2 = this.random.nextGaussian() * 0.02D;
                                            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), 0, d0, d1, d2, 0.5F);
                                        }
                                    }
                                    if (chestBlock.getBlockState().is(ModTags.Blocks.RAIDING_CHESTS)) {
                                        this.setDumpChestPos(blockPos);
                                        this.setDumpChestDim(this.level.dimension());
                                    } else {
                                        this.setChestPos(blockPos);
                                        this.setChestDim(this.level.dimension());
                                    }
                                    return InteractionResult.SUCCESS;
                                }
                            }
                        }
                    }
                    return InteractionResult.FAIL;
                }
            }
        }
        return super.mobInteract(pPlayer, p_230254_2_);
    }

    public static class GolemHarvestGoal extends Goal {
        private static final int SCAN_INTERVAL = 20;
        private static final int MAX_WORK_TIME = 600;
        private static final int MAX_TICKS_PER_TARGET = 100;
        private static final int HARVEST_PAUSE = 5;
        private static final long SKIP_TIME = 400L;
        public MudGolem servant;
        @Nullable
        private BlockPos targetPos;
        @Nullable
        private BlockPos replantPos;
        @Nullable
        private Item replantSeed;
        private long nextScanTime;
        private int workTime;
        private int ticksOnTarget;
        private int actionCooldown;
        private final Map<BlockPos, Long> skippedPositions = new HashMap<>();

        public GolemHarvestGoal(MudGolem servant){
            this.servant = servant;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.servant.getTarget() != null){
                return false;
            } else if (this.servant.getLastHurtByMob() != null){
                return false;
            } else if (this.servant.shouldEmptyInventory()){
                return false;
            } else {
                long gameTime = this.servant.level.getGameTime();
                if (gameTime < this.nextScanTime) {
                    return false;
                }
                this.nextScanTime = gameTime + SCAN_INTERVAL;
                this.targetPos = this.findTarget();
                return this.targetPos != null;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.targetPos != null
                    && this.servant.getTarget() == null
                    && this.workTime < MAX_WORK_TIME;
        }

        @Override
        public void start() {
            super.start();
            this.workTime = 0;
            this.ticksOnTarget = 0;
            this.actionCooldown = 0;
            this.moveToTarget();
        }

        @Override
        public void stop() {
            super.stop();
            this.servant.getNavigation().stop();
            this.targetPos = null;
            this.replantPos = null;
            this.replantSeed = null;
            this.workTime = 0;
            this.nextScanTime = this.servant.level.getGameTime() + 10L;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            super.tick();
            ++this.workTime;
            if (this.targetPos == null) {
                return;
            }
            Level level = this.servant.level;
            if (this.servant.isPlanting()) {
                this.servant.getNavigation().stop();
                this.servant.getLookControl().setLookAt(this.targetPos.getCenter());
                return;
            }
            if (this.actionCooldown > 0) {
                --this.actionCooldown;
                this.servant.getLookControl().setLookAt(this.targetPos.getCenter());
                return;
            }
            if (!this.isValidTarget(level, this.targetPos)) {
                this.pickNextTarget();
                return;
            }
            if (this.isCloseEnough(this.targetPos)) {
                this.servant.getLookControl().setLookAt(this.targetPos.getCenter());
                this.work(level, this.targetPos);
            } else {
                ++this.ticksOnTarget;
                if (this.ticksOnTarget > MAX_TICKS_PER_TARGET) {
                    this.skippedPositions.put(this.targetPos.immutable(), level.getGameTime() + SKIP_TIME);
                    this.pickNextTarget();
                    return;
                }
                this.servant.getLookControl().setLookAt(this.targetPos.getCenter());
                if (this.servant.getNavigation().isDone() || this.ticksOnTarget % 20 == 0) {
                    this.moveToTarget();
                }
            }
        }

        private void work(Level level, BlockPos pos) {
            BlockState blockstate = level.getBlockState(pos);
            Block block = blockstate.getBlock();
            if (block instanceof CropBlock cropBlock && cropBlock.isMaxAge(blockstate)) {
                Item seed = cropBlock.getCloneItemStack(level, pos, blockstate).getItem();
                if (this.harvest(level, pos, blockstate)) {
                    this.servant.swing(InteractionHand.MAIN_HAND);
                    this.replantPos = pos.immutable();
                    this.replantSeed = seed;
                    this.actionCooldown = HARVEST_PAUSE;
                } else {
                    this.skippedPositions.put(pos.immutable(), level.getGameTime() + SKIP_TIME);
                    this.pickNextTarget();
                }
            } else if (this.isStemFruit(level, pos)) {
                if (this.harvest(level, pos, blockstate)) {
                    this.servant.swing(InteractionHand.MAIN_HAND);
                    this.actionCooldown = HARVEST_PAUSE;
                } else {
                    this.skippedPositions.put(pos.immutable(), level.getGameTime() + SKIP_TIME);
                    this.pickNextTarget();
                }
            } else if (this.isEmptyFarmland(level, pos)) {
                if (!this.plant(level, pos)) {
                    this.skippedPositions.put(pos.immutable(), level.getGameTime() + SKIP_TIME);
                }
                this.pickNextTarget();
            } else {
                this.pickNextTarget();
            }
        }

        private boolean harvest(Level level, BlockPos pos, BlockState blockstate) {
            if (!(level instanceof ServerLevel serverLevel)) {
                return level.destroyBlock(pos, true, this.servant);
            }
            List<ItemStack> drops = Block.getDrops(blockstate, serverLevel, pos, level.getBlockEntity(pos), this.servant, ItemStack.EMPTY);
            if (!level.destroyBlock(pos, false, this.servant)) {
                return false;
            }
            SimpleContainer simplecontainer = this.servant.getInventory();
            for (ItemStack drop : drops) {
                ItemStack leftover = simplecontainer.addItem(drop);
                if (!leftover.isEmpty()) {
                    Block.popResource(level, pos, leftover);
                }
            }
            return true;
        }

        private boolean plant(Level level, BlockPos pos) {
            int slot = this.findSeedSlot(level, pos);
            if (slot < 0) {
                return false;
            }
            SimpleContainer simplecontainer = this.servant.getInventory();
            ItemStack itemstack = simplecontainer.getItem(slot);
            boolean flag = false;
            if (itemstack.getItem() instanceof BlockItem blockitem) {
                BlockState blockstate1 = blockitem.getBlock().defaultBlockState();
                level.setBlockAndUpdate(pos, blockstate1);
                level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(this.servant, blockstate1));
                flag = true;
            } else if (itemstack.getItem() instanceof net.minecraftforge.common.IPlantable plantable) {
                level.setBlock(pos, plantable.getPlant(level, pos), 3);
                flag = true;
            }
            if (flag) {
                level.playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
                this.servant.startPlantAnimation();
                itemstack.shrink(1);
                if (itemstack.isEmpty()) {
                    simplecontainer.setItem(slot, ItemStack.EMPTY);
                }
                if (pos.equals(this.replantPos)) {
                    this.replantPos = null;
                    this.replantSeed = null;
                }
            }
            return flag;
        }

        private int findSeedSlot(Level level, BlockPos pos) {
            List<Item> preferred = new ArrayList<>();
            if (this.replantSeed != null && pos.equals(this.replantPos)) {
                preferred.add(this.replantSeed);
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos neighbour = pos.relative(direction);
                BlockState neighbourState = level.getBlockState(neighbour);
                if (neighbourState.getBlock() instanceof CropBlock cropBlock) {
                    Item seed = cropBlock.getCloneItemStack(level, neighbour, neighbourState).getItem();
                    if (!preferred.contains(seed)) {
                        preferred.add(seed);
                    }
                }
            }
            for (Item item : preferred) {
                int slot = this.findPlantableSlot(level, pos, item);
                if (slot >= 0) {
                    return slot;
                }
            }
            return this.findPlantableSlot(level, pos, null);
        }

        private int findPlantableSlot(Level level, BlockPos pos, @Nullable Item only) {
            SimpleContainer simplecontainer = this.servant.getInventory();
            for (int i = 0; i < simplecontainer.getContainerSize(); ++i) {
                ItemStack itemstack = simplecontainer.getItem(i);
                if (itemstack.isEmpty() || (only != null && !itemstack.is(only))) {
                    continue;
                }
                if (this.canPlant(level, pos, itemstack)) {
                    return i;
                }
            }
            return -1;
        }

        private boolean canPlant(Level level, BlockPos pos, ItemStack itemstack) {
            if (!validSeed(itemstack)) {
                return false;
            }
            BlockPos below = pos.below();
            BlockState soil = level.getBlockState(below);
            if (itemstack.getItem() instanceof BlockItem blockitem) {
                Block block = blockitem.getBlock();
                if (block instanceof net.minecraftforge.common.IPlantable plantable) {
                    return soil.canSustainPlant(level, below, Direction.UP, plantable);
                }
                return block.defaultBlockState().canSurvive(level, pos);
            } else if (itemstack.getItem() instanceof net.minecraftforge.common.IPlantable plantable) {
                return plantable.getPlantType(level, pos) == net.minecraftforge.common.PlantType.CROP
                        && soil.canSustainPlant(level, below, Direction.UP, plantable);
            }
            return false;
        }

        private boolean isCloseEnough(BlockPos pos) {
            return pos.closerToCenterThan(this.servant.position(), 2.0D);
        }

        private void moveToTarget() {
            if (this.targetPos != null) {
                this.servant.getLookControl().setLookAt(this.targetPos.getCenter());
                this.servant.getNavigation().moveTo(this.targetPos.getX() + 0.5D, this.targetPos.getY(), this.targetPos.getZ() + 0.5D, 1.0F);
            }
        }

        private void pickNextTarget() {
            this.ticksOnTarget = 0;
            this.targetPos = this.findTarget();
            if (this.targetPos != null) {
                this.moveToTarget();
            }
        }

        @Nullable
        private BlockPos findTarget() {
            Level level = this.servant.level;
            long gameTime = level.getGameTime();
            this.skippedPositions.values().removeIf(time -> time <= gameTime);
            Set<Item> cropSeeds = this.servant.getNearbyCropSeeds();
            cropSeeds.clear();

            BlockPos origin = this.servant.blockPosition();
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            BlockPos best = null;
            double bestDistance = Double.MAX_VALUE;
            int below = 2;
            int above = 1;
            int xz = 6;
            int ties = 0;

            for (int x = -xz; x <= xz; ++x) {
                for (int y = -below; y <= above; ++y) {
                    for (int z = -xz; z <= xz; ++z) {
                        mutable.setWithOffset(origin, x, y, z);
                        BlockState blockstate = level.getBlockState(mutable);
                        if (blockstate.getBlock() instanceof CropBlock cropBlock) {
                            cropSeeds.add(cropBlock.getCloneItemStack(level, mutable, blockstate).getItem());
                        }
                        if (this.skippedPositions.containsKey(mutable)) {
                            continue;
                        }
                        if (this.servant.isGuardingArea() && !this.servant.isWithinGuard(mutable)) {
                            continue;
                        }
                        if (this.isValidTarget(level, mutable)) {
                            double distance = this.servant.distanceToSqr(mutable.getX() + 0.5D, mutable.getY(), mutable.getZ() + 0.5D);
                            if (distance < bestDistance - 0.01D) {
                                bestDistance = distance;
                                best = mutable.immutable();
                                ties = 1;
                            } else if (distance <= bestDistance + 0.01D) {
                                ++ties;
                                if (level.getRandom().nextInt(ties) == 0) {
                                    best = mutable.immutable();
                                }
                            }
                        }
                    }
                }
            }
            return best;
        }

        private boolean isEmptyFarmland(Level level, BlockPos pos) {
            return level.getBlockState(pos).isAir() && isFarmland(level, pos.below());
        }

        private boolean isStemFruit(Level level, BlockPos pos) {
            if (!(level.getBlockState(pos).getBlock() instanceof StemGrownBlock)) {
                return false;
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockState stem = level.getBlockState(pos.relative(direction));
                if (stem.getBlock() instanceof AttachedStemBlock
                        && stem.getValue(AttachedStemBlock.FACING) == direction.getOpposite()) {
                    return true;
                }
            }
            return false;
        }

        private boolean isNextToStem(Level level, BlockPos pos) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                Block block = level.getBlockState(pos.relative(direction)).getBlock();
                if (block instanceof StemBlock || block instanceof AttachedStemBlock) {
                    return true;
                }
            }
            return false;
        }

        private boolean isValidTarget(Level level, BlockPos pos) {
            BlockState blockstate = level.getBlockState(pos);
            Block block = blockstate.getBlock();
            if (block instanceof CropBlock cropBlock && cropBlock.isMaxAge(blockstate)) {
                return true;
            }
            if (this.isStemFruit(level, pos)) {
                return true;
            }
            return this.isEmptyFarmland(level, pos)
                    && !this.isNextToStem(level, pos)
                    && this.findPlantableSlot(level, pos, null) >= 0;
        }
    }

    public static class GolemBonemealGoal extends Goal {
        public MudGolem servant;
        private long lastBonemealingSession;
        private int timeWorkedSoFar;
        private int ticksOnTarget;
        private Optional<BlockPos> cropPos = Optional.empty();

        public GolemBonemealGoal(MudGolem servant){
            this.servant = servant;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.servant.getTarget() != null){
                return false;
            } else if (!(this.servant.getMainHandItem().isEmpty() || this.servant.getMainHandItem().is(Items.BONE_MEAL) || this.servant.getOffhandItem().isEmpty() || this.servant.getOffhandItem().is(Items.BONE_MEAL))){
                return false;
            } else if ((this.lastBonemealingSession == 0L || this.lastBonemealingSession + 100L <= this.servant.level.getGameTime())) {
                if (this.servant.getInventory().countItem(Items.BONE_MEAL) <= 0) {
                    return false;
                } else {
                    this.cropPos = this.pickNextTarget(this.servant.level, this.servant);
                    return this.cropPos.isPresent();
                }
            } else {
                return false;
            }
        }

        @Override
        public boolean canContinueToUse() {
            return this.timeWorkedSoFar < 80 && this.cropPos.isPresent();
        }

        public void start() {
            this.setCurrentCropAsTarget(this.servant);
            this.timeWorkedSoFar = 0;
            this.ticksOnTarget = 0;
        }

        @Override
        public void stop() {
            super.stop();
            this.lastBonemealingSession = this.servant.level.getGameTime();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            super.tick();
            if (this.cropPos.isPresent()) {
                BlockPos blockpos = this.cropPos.get();
                if (blockpos.closerToCenterThan(this.servant.position(), 2.0D)){
                    if (!this.servant.isPlanting()) {
                        ItemStack itemstack = ItemStack.EMPTY;
                        SimpleContainer simplecontainer = this.servant.getInventory();
                        int i = simplecontainer.getContainerSize();

                        for (int j = 0; j < i; ++j) {
                            ItemStack itemstack1 = simplecontainer.getItem(j);
                            if (itemstack1.is(Items.BONE_MEAL)) {
                                itemstack = itemstack1;
                                break;
                            }
                        }

                        if (!itemstack.isEmpty() && BoneMealItem.growCrop(itemstack, this.servant.level, blockpos)) {
                            this.servant.level.levelEvent(1505, blockpos, 0);
                            itemstack.shrink(1);
                            this.servant.startPlantAnimation();
                            this.cropPos = this.pickNextTarget(this.servant.level, this.servant);
                            this.ticksOnTarget = 0;
                        }

                        ++this.timeWorkedSoFar;
                    } else {
                        this.servant.getNavigation().stop();
                    }
                } else if (!this.servant.isPlanting()) {
                    ++this.ticksOnTarget;
                    if (this.ticksOnTarget > 100) {
                        this.ticksOnTarget = 0;
                        this.timeWorkedSoFar += 20;
                        this.cropPos = this.pickNextTarget(this.servant.level, this.servant);
                        this.setCurrentCropAsTarget(this.servant);
                    } else if (this.servant.getNavigation().isDone() || this.ticksOnTarget % 20 == 0) {
                        this.setCurrentCropAsTarget(this.servant);
                    }
                } else {
                    this.servant.getNavigation().stop();
                }
            }
        }

        private void setCurrentCropAsTarget(MudGolem p_24481_) {
            this.cropPos.ifPresent((p_24484_) -> {
                p_24481_.getLookControl().setLookAt(p_24484_.getCenter());
                p_24481_.getNavigation().moveTo(p_24484_.getCenter().x(), p_24484_.getCenter().y(), p_24484_.getCenter().z(), 1.0F);
            });
        }

        private Optional<BlockPos> pickNextTarget(Level level, MudGolem golem) {
            List<BlockPos> list = new ArrayList<>();
            BlockPos origin = golem.blockPosition();
            BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
            int below = 2;
            int above = 1;
            int xz = 6;

            for (int x = -xz; x <= xz; ++x) {
                for (int y = -below; y <= above; ++y) {
                    for (int z = -xz; z <= xz; ++z) {
                        mutable.setWithOffset(origin, x, y, z);
                        if (golem.isGuardingArea() && !golem.isWithinGuard(mutable)) {
                            continue;
                        }
                        if (this.validPos(mutable, level)) {
                            list.add(mutable.immutable());
                        }
                    }
                }
            }
            if (list.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(list.get(level.getRandom().nextInt(list.size())));
        }

        private boolean validPos(BlockPos blockPos, Level level) {
            BlockState blockstate = level.getBlockState(blockPos);
            Block block = blockstate.getBlock();
            return (block instanceof CropBlock cropBlock && !cropBlock.isMaxAge(blockstate)) || (block instanceof StemBlock stemBlock && stemBlock.isValidBonemealTarget(level, blockPos, blockstate, level.isClientSide));
        }
    }

    public static class GolemPutLootChestGoal<T extends MudGolem> extends IllagerStoreChestGoal<T> {

        public GolemPutLootChestGoal(T golem) {
            super(golem);
            this.predicate = golem::shouldDeposit;
            this.chestPredicate = itemStack -> true;
        }

        @Override
        protected boolean findNearestBlock() {
            BlockPos pos = null;
            if (this.hasDumpChest()) {
                pos = this.illager.getDumpChestPos();
            } else if (this.hasRegularChest()) {
                pos = this.illager.getChestPos();
            }
            if (pos == null) {
                return false;
            }
            this.blockPos = pos;
            return this.illager.distanceToSqr(pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F) <= Mth.square(this.searchRange);
        }

        @Override
        public void chestInteract(Container container) {
            SimpleContainer inventory = this.illager.getInventory();
            Map<Item, Integer> supplyExcess = new HashMap<>();

            for (int invSlot = 0; invSlot < inventory.getContainerSize(); ++invSlot) {
                ItemStack itemStack = inventory.getItem(invSlot);

                if (itemStack.isEmpty()) {
                    continue;
                }

                int toMove;
                if (isFarmSupply(itemStack)) {
                    Item item = itemStack.getItem();
                    int limit = getSupplyLimit(itemStack);
                    int excess = supplyExcess.computeIfAbsent(item, i -> Math.max(0, inventory.countItem(i) - limit));
                    toMove = Math.min(excess, itemStack.getCount());
                    supplyExcess.put(item, excess - toMove);
                } else {
                    toMove = itemStack.getCount();
                }

                if (toMove <= 0) {
                    continue;
                }

                ItemStack moving = itemStack.split(toMove);
                insertIntoContainer(container, moving);
                if (!moving.isEmpty()) {
                    if (itemStack.isEmpty()) {
                        inventory.setItem(invSlot, moving);
                    } else {
                        itemStack.grow(moving.getCount());
                    }
                } else if (itemStack.isEmpty()) {
                    inventory.setItem(invSlot, ItemStack.EMPTY);
                }
            }
            inventory.setChanged();
        }

        private static void insertIntoContainer(Container container, ItemStack stack) {
            for (int chestSlot = 0; chestSlot < container.getContainerSize() && !stack.isEmpty(); ++chestSlot) {
                ItemStack chestItem = container.getItem(chestSlot);
                if (!chestItem.isEmpty() && ItemStack.isSameItemSameTags(chestItem, stack)) {
                    int space = Math.min(container.getMaxStackSize(), chestItem.getMaxStackSize()) - chestItem.getCount();
                    if (space > 0) {
                        int amount = Math.min(space, stack.getCount());
                        chestItem.grow(amount);
                        stack.shrink(amount);
                        container.setChanged();
                    }
                }
            }
            for (int chestSlot = 0; chestSlot < container.getContainerSize() && !stack.isEmpty(); ++chestSlot) {
                if (container.getItem(chestSlot).isEmpty() && container.canPlaceItem(chestSlot, stack)) {
                    int amount = Math.min(stack.getCount(), Math.min(container.getMaxStackSize(), stack.getMaxStackSize()));
                    container.setItem(chestSlot, stack.split(amount));
                    container.setChanged();
                }
            }
        }
    }

    public static class GolemRestockChestGoal<T extends MudGolem> extends IllagerChestGoal<T> {
        private long nextCheckTime;
        private boolean running;

        public GolemRestockChestGoal(T golem) {
            super(golem);
            this.chestPredicate = golem::wantsFromChest;
        }

        @Override
        public boolean hasItemInInv() {
            return true;
        }

        @Override
        public boolean canUse() {
            if (!this.running) {
                long gameTime = this.illager.level.getGameTime();
                if (gameTime < this.nextCheckTime) {
                    return false;
                }
                this.nextCheckTime = gameTime + 40L;
            }
            return super.canUse();
        }

        @Override
        public void start() {
            super.start();
            this.running = true;
        }

        @Override
        public void stop() {
            super.stop();
            this.running = false;
        }

        @Override
        protected boolean findNearestBlock() {
            BlockPos pos = this.getSupplyChestPos();
            if (pos == null) {
                return false;
            }
            this.blockPos = pos;
            return this.illager.distanceToSqr(pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F) <= Mth.square(this.searchRange)
                    && this.isChestRaidable(this.illager.level, pos);
        }

        @Nullable
        private BlockPos getSupplyChestPos() {
            if (this.illager.getChestPos() != null && this.isUsableChest(this.illager.getChestPos(), this.illager.getChestLevel())) {
                return this.illager.getChestPos();
            }
            return null;
        }

        private boolean isUsableChest(@Nullable BlockPos pos, ResourceKey<Level> dimension) {
            if (pos == null || dimension != this.illager.level.dimension() || !this.illager.level.isLoaded(pos)) {
                return false;
            }
            if (this.illager.getBoundPos() != null && !this.illager.isWithinGuard(pos)) {
                return false;
            }
            return this.getChest(this.illager.level, pos) != null;
        }

        @Override
        public void chestInteract(Container container) {
            SimpleContainer inventory = this.illager.getInventory();
            for (int chestSlot = 0; chestSlot < container.getContainerSize(); ++chestSlot) {
                ItemStack chestItem = container.getItem(chestSlot);
                if (!this.illager.wantsFromChest(chestItem)) {
                    continue;
                }
                int need = getSupplyLimit(chestItem) - inventory.countItem(chestItem.getItem());
                if (need <= 0) {
                    continue;
                }
                ItemStack taken = chestItem.split(Math.min(need, chestItem.getCount()));
                ItemStack leftover = inventory.addItem(taken);
                if (!leftover.isEmpty()) {
                    if (chestItem.isEmpty()) {
                        container.setItem(chestSlot, leftover);
                    } else {
                        chestItem.grow(leftover.getCount());
                    }
                } else if (chestItem.isEmpty()) {
                    container.setItem(chestSlot, ItemStack.EMPTY);
                }
                container.setChanged();
            }
            inventory.setChanged();
        }
    }
}
