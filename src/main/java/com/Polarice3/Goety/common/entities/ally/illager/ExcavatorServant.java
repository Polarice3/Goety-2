package com.Polarice3.Goety.common.entities.ally.illager;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.entities.ai.ModMeleeAttackGoal;
import com.Polarice3.Goety.common.entities.ai.excavator.ExcavationOrder;
import com.Polarice3.Goety.common.entities.ai.excavator.ExcavatorQuarryGoal;
import com.Polarice3.Goety.common.entities.ai.excavator.ExcavatorTunnelGoal;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.magic.ExcavationPlan;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.init.ModTags;
import com.Polarice3.Goety.utils.CuriosFinder;
import com.Polarice3.Goety.utils.ItemHelper;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MobUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class ExcavatorServant extends AbstractIllagerServant {
    private static final EntityDataAccessor<Boolean> BACKPACK = SynchedEntityData.defineId(ExcavatorServant.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> MINING = SynchedEntityData.defineId(ExcavatorServant.class, EntityDataSerializers.BOOLEAN);
    @Nullable
    private ExcavationOrder excavation;
    private boolean helpingExcavation;
    @Nullable
    private BlockPos excavationGuardPos;
    @Nullable
    private BlockPos excavationTripPos;
    @Nullable
    private BlockPos excavationWaypoint;
    @Nullable
    private ExcavationOrder returnOrder;
    @Nullable
    private BlockPos returnChest;
    @Nullable
    private String finishReport;
    private boolean returnFollow;
    private int depositCooldown;
    private int pickaxeCooldown;
    private int torchCooldown;
    private int torchRunner = -1;
    private int groupTorches;
    private boolean torchStartCheck;
    private int torchStartTicks;
    private int siteStuckTicks;
    public int breakProgress;
    private double siteBestDistance = Double.MAX_VALUE;
    private boolean waitingForOthers;
    private boolean pendingLeaderJoin;
    private int workStuckTicks;
    private int mineDelay;
    public static final int MINE_DELAY = 5;
    public static final int TORCH_STOCK = 16;
    public static final int SITE_STUCK_TICKS = 200;
    public static final int WORK_STUCK_TICKS = MathHelper.secondsToTicks(15);
    public static final float LONG_PATH_RANGE = 64.0F;
    public static final float LONG_PATH_NODES = 8.0F;

    public ExcavatorServant(EntityType<? extends Owned> type, Level worldIn) {
        super(type, worldIn);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new ExcavatorBreakDoorGoal(this));
        this.goalSelector.addGoal(2, new ExcavatorFetchPickaxeGoal(this));
        this.goalSelector.addGoal(2, new ExcavatorStockUpTorchesGoal(this));
        this.goalSelector.addGoal(2, new ExcavatorDepositGoal(this));
        this.goalSelector.addGoal(2, new ExcavatorReturnGoal(this));
        this.goalSelector.addGoal(3, new ExcavateGoal(this));
        this.goalSelector.addGoal(4, new ModMeleeAttackGoal(this, 1.0D, false));
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.MAX_HEALTH, AttributesConfig.ExcavatorServantHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.ExcavatorServantArmor.get())
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.ExcavatorServantDamage.get());
    }

    public void setConfigurableAttributes(){
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.ExcavatorServantHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.ExcavatorServantArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE), AttributesConfig.ExcavatorServantDamage.get());
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(BACKPACK, false);
        this.entityData.define(MINING, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putBoolean("HasBackpack", this.hasBackpack());
        pCompound.putInt("BreakProgress", this.getBreakProgress());
        if (this.excavation != null) {
            pCompound.put("Excavation", this.excavation.save());
        }
        pCompound.putBoolean("HelpingExcavation", this.helpingExcavation);
        if (this.excavationGuardPos != null) {
            pCompound.put("ExcavationGuard", NbtUtils.writeBlockPos(this.excavationGuardPos));
        }
        if (this.returnOrder != null && this.returnChest != null) {
            pCompound.put("ExcavationReturn", this.returnOrder.save());
            pCompound.put("ExcavationReturnChest", NbtUtils.writeBlockPos(this.returnChest));
            pCompound.putBoolean("ExcavationReturnFollow", this.returnFollow);
        }
        if (this.getFinishReport() != null) {
            pCompound.putString("FinishReport", this.getFinishReport());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (pCompound.contains("HasBackpack")){
            this.setBackpack(pCompound.getBoolean("HasBackpack"));
        }
        if (pCompound.contains("BreakProgress")){
            this.setBreakProgress(pCompound.getInt("BreakProgress"));
        }
        if (pCompound.contains("Excavation")) {
            this.excavation = ExcavationOrder.load(pCompound.getCompound("Excavation"));
        }
        this.helpingExcavation = pCompound.getBoolean("HelpingExcavation");
        if (pCompound.contains("ExcavationGuard")) {
            this.excavationGuardPos = NbtUtils.readBlockPos(pCompound.getCompound("ExcavationGuard"));
        }
        if (pCompound.contains("ExcavationReturn") && pCompound.contains("ExcavationReturnChest")) {
            this.returnOrder = ExcavationOrder.load(pCompound.getCompound("ExcavationReturn"));
            this.returnChest = NbtUtils.readBlockPos(pCompound.getCompound("ExcavationReturnChest"));
            this.returnFollow = pCompound.getBoolean("ExcavationReturnFollow");
        }
        if (pCompound.contains("FinishReport")) {
            this.setFinishReport(pCompound.getString("FinishReport"));
        }
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new ExcavatorNavigation(this, level);
    }

    @Override
    public int getBaseInvSize() {
        return 16;
    }

    public void setBackpack(boolean backpack) {
        this.entityData.set(BACKPACK, backpack);
    }

    public boolean hasBackpack() {
        return this.entityData.get(BACKPACK);
    }

    public void setMining(boolean mining) {
        if (this.isMining() != mining) {
            this.entityData.set(MINING, mining);
        }
    }

    public boolean isMining() {
        return this.entityData.get(MINING);
    }

    public void setBreakProgress(int progress) {
        this.breakProgress = progress;
    }

    public void breaking() {
        this.setBreakProgress(this.getBreakProgress() + 1);
    }

    public void resetBreakProgress() {
        if (this.getBreakProgress() > 0) {
            this.setBreakProgress(0);
        }
    }

    public int getBreakProgress() {
        return this.breakProgress;
    }

    public void setFinishReport(@Nullable String string) {
        this.finishReport = string;
    }

    @Nullable
    public String getFinishReport() {
        return this.finishReport;
    }

    public IllagerServantArmPose getArmPose() {
        if (this.isMining()) {
            return IllagerServantArmPose.BREAKING;
        } else if (this.isAggressive()) {
            return IllagerServantArmPose.ATTACKING;
        } else {
            return this.isCelebrating() ? IllagerServantArmPose.CELEBRATING : IllagerServantArmPose.NEUTRAL;
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.EXCAVATOR_AMBIENT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource p_21239_) {
        return ModSounds.EXCAVATOR_HURT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.EXCAVATOR_DEATH.get();
    }

    @Override
    protected void playStepSound(BlockPos p_20135_, BlockState p_20136_) {
        this.playSound(ModSounds.EXCAVATOR_STEP.get(), 0.15F, 1.0F);
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return ModSounds.EXCAVATOR_CELEBRATE.get();
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34088_, DifficultyInstance p_34089_, MobSpawnType p_34090_, @Nullable SpawnGroupData p_34091_, @Nullable CompoundTag p_34092_) {
        SpawnGroupData spawngroupdata = super.finalizeSpawn(p_34088_, p_34089_, p_34090_, p_34091_, p_34092_);
        RandomSource randomsource = p_34088_.getRandom();
        this.populateDefaultEquipmentSlots(randomsource, p_34089_);
        this.populateDefaultEquipmentEnchantments(randomsource, p_34089_);
        this.setBackpack(randomsource.nextBoolean());
        return spawngroupdata;
    }

    protected void populateDefaultEquipmentSlots(RandomSource p_219149_, DifficultyInstance p_219150_) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_PICKAXE));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    public void setLeader(@Nullable RaiderServant livingEntity) {
        super.setLeader(livingEntity);
        this.pendingLeaderJoin = livingEntity instanceof ExcavatorServant servant && servant.excavation != null;
    }

    public BlockState getLandingBlock() {
        return ModBlocks.COBBLED_OMINOUS_STONE_BLOCK.get().defaultBlockState();
    }

    public BlockState getStairBlock() {
        return ModBlocks.COBBLED_OMINOUS_STONE_STAIRS.get().defaultBlockState();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            if (this.isAlive() && this.tickCount % 5 == 0) {
                Vec3 firePos = this.getCandleTipPos(1.0F);
                ParticleOptions options = this.level.getRandom().nextFloat() <= 0.75F ? ModParticleTypes.SMALL_FIRE_DROP.get() : ModParticleTypes.SMALL_FIRE_REVERSIBLE.get();
                this.level.addParticle(options, firePos.x, firePos.y, firePos.z, 0, 0, 0);
            }
        } else {
            this.excavationTick();
        }
    }

    @Nullable
    public ExcavationOrder getActiveExcavation() {
        if (this.excavation != null) {
            return this.excavation;
        }
        if (this.helpingExcavation && this.getLeader() instanceof ExcavatorServant leader) {
            return leader.excavation;
        }
        return null;
    }

    public boolean isExcavating() {
        return this.getActiveExcavation() != null;
    }

    public boolean isReturningFromExcavation() {
        return this.returnOrder != null && this.returnChest != null;
    }

    @Nullable
    public ExcavationOrder getRoutingOrder() {
        ExcavationOrder order = this.getActiveExcavation();
        return order != null ? order : this.returnOrder;
    }

    public boolean hasPickaxe() {
        return !this.getMainHandItem().isEmpty() && this.isMainWeapon(this.getMainHandItem());
    }

    protected void excavationTick() {
        if (this.depositCooldown > 0) {
            --this.depositCooldown;
        }
        if (this.pickaxeCooldown > 0) {
            --this.pickaxeCooldown;
        }
        if (this.torchCooldown > 0) {
            --this.torchCooldown;
        }
        if (this.mineDelay > 0) {
            --this.mineDelay;
        }
        if (this.isMining()) {
            this.breaking();
            if (this.getBreakProgress() % 100 == 0) {
                ItemStack tool = this.getMainHandItem();
                if (!tool.isEmpty() && tool.isDamageableItem()) {
                    ItemHelper.hurtAndBreak(tool, 5, this);
                }
                this.resetBreakProgress();
            }
        } else if (this.getBreakProgress() > 0) {
            this.resetBreakProgress();
        }
        if (this.pendingLeaderJoin) {
            this.pendingLeaderJoin = false;
            this.joinLeaderExcavation();
        }
        if (this.excavation != null) {
            if (this.excavationStanceChanged() || this.level.dimension() != this.excavation.getDimension()) {
                this.stopExcavation("info.goety.excavate.stopped");
                this.level.broadcastEntityEvent(this, (byte) 101);
                return;
            }
            this.excavation.tick(this);
            ExcavationOrder.FinishReason reason = this.excavation.getFinishReason();
            if (reason != null) {
                ExcavationOrder finished = this.excavation;
                this.stopExcavation(reason.getFinishKey());
                this.startReturn(finished, false);
                if (reason == ExcavationOrder.FinishReason.OBSTACLE) {
                    this.level.broadcastEntityEvent(this, (byte) 101);
                } else {
                    this.level.broadcastEntityEvent(this, (byte) 102);
                }
                return;
            }
            this.updateExcavationGuard(this.excavation);
            this.torchHolderTick();
        } else if (this.helpingExcavation) {
            RaiderServant leader = this.getLeader();
            if (!(leader instanceof ExcavatorServant excavator)) {
                if (this.tickCount > 100) {
                    this.stopHelping(false);
                }
                return;
            }
            if (this.excavationStanceChanged()) {
                this.stopHelping(false);
                return;
            }
            if (excavator.excavation == null) {
                ExcavationOrder finished = excavator.returnOrder;
                this.stopHelping(finished == null);
                if (finished != null && !this.startReturn(finished, true)) {
                    this.setFollowing();
                }
                return;
            }
            this.updateExcavationGuard(excavator.excavation);
        } else if (this.isReturningFromExcavation()) {
            if (this.excavationStanceChanged()) {
                this.clearReturn();
            } else {
                this.updateExcavationGuard(this.returnOrder);
            }
        } else {
            this.setMining(false);
        }
        this.updateExcavationNotice();
    }

    protected boolean excavationStanceChanged() {
        return !this.isGuardingArea()
                || this.isPatrolling()
                || this.excavationGuardPos == null
                || !this.excavationGuardPos.equals(this.getBoundPos());
    }

    protected BlockPos getExcavationAnchor(ExcavationOrder order) {
        if (this.returnChest != null && order == this.returnOrder) {
            return this.returnChest;
        }
        return this.excavationTripPos != null ? this.excavationTripPos : order.getGuardPos();
    }

    protected boolean isFarFromAnchor(ExcavationOrder order) {
        return this.distanceToSqr(Vec3.atBottomCenterOf(this.getExcavationAnchor(order))) > Mth.square(GUARDING_RANGE - 1);
    }

    protected void updateExcavationGuard(ExcavationOrder order) {
        if (this.excavationWaypoint != null && !this.isFarFromAnchor(order)) {
            this.excavationWaypoint = null;
        }
        BlockPos guardPos = this.excavationWaypoint != null ? this.excavationWaypoint : this.getExcavationAnchor(order);
        if (!guardPos.equals(this.excavationGuardPos)) {
            this.excavationGuardPos = guardPos;
            this.setBoundPos(guardPos);
        }
    }

    public void setExcavationTrip(@Nullable BlockPos tripPos) {
        this.excavationTripPos = tripPos;
        this.excavationWaypoint = null;
        ExcavationOrder order = this.getActiveExcavation();
        if (order != null && !this.excavationStanceChanged()) {
            this.updateExcavationGuard(order);
        }
    }

    public void moveExcavator(Vec3 target, double speed) {
        ExcavationOrder order = this.getRoutingOrder();
        if (order != null && !this.excavationStanceChanged()) {
            this.excavationWaypoint = this.isFarFromAnchor(order) ? BlockPos.containing(target) : null;
            this.updateExcavationGuard(order);
            if (this.excavationWaypoint != null) {
                speed = 1.0D;
            }
        }
        this.getNavigation().moveTo(target.x, target.y, target.z, speed);
    }

    protected boolean startReturn(ExcavationOrder finished, boolean followAfter) {
        BlockPos chest = this.findDepositChest();
        if (chest == null) {
            if (this.getDumpChestPos() != null && this.getDumpChestLevel() == this.level.dimension() && getContainer(this.level, this.getDumpChestPos()) != null) {
                chest = this.getDumpChestPos();
            } else if (this.getChestPos() != null && this.getChestLevel() == this.level.dimension() && getContainer(this.level, this.getChestPos()) != null) {
                chest = this.getChestPos();
            }
        }
        if (chest == null) {
            return false;
        }
        this.returnOrder = finished;
        this.returnChest = chest;
        this.returnFollow = followAfter;
        this.excavationTripPos = null;
        this.excavationWaypoint = null;
        this.clearPatrol();
        this.setWandering(false);
        this.setStaying(false);
        this.excavationGuardPos = chest;
        this.setBoundPos(chest);
        return true;
    }

    protected void finishReturn() {
        boolean follow = this.returnFollow;
        if (this.returnChest != null && !this.excavationStanceChanged()) {
            this.setBoundPos(this.returnChest);
        }
        this.clearReturn();
        if (follow && this.getLeader() != null) {
            this.setFollowing();
        }
    }

    protected void clearReturn() {
        this.returnOrder = null;
        this.returnChest = null;
        this.returnFollow = false;
        this.excavationWaypoint = null;
        this.excavationGuardPos = null;
    }

    protected void updateExcavationNotice() {
        String notice = "";
        if (this.isReturningFromExcavation()) {
            notice = "chest_deposit";
        } else if (this.getFinishReport() != null) {
            notice = "report";
        } else if (!this.hasPickaxe()) {
            if (this.pickaxeCooldown > 0) {
                notice = "chest_unreachable";
            } else if (this.findPickaxeChest() != null) {
                notice = "fetch_pickaxe";
            } else if (!this.isLeader()) {
                notice = "no_pickaxe";
            }
        } else if (this.wantsTorchTrip() && this.findTorchChest() != null) {
            notice = "fetch_torch";
        } else if (this.inventoryFull()) {
            if (this.depositCooldown <= 0) {
                if (this.findDepositChest() == null) {
                    notice = this.hasBoundChest() ? "chest_full" : "inventory_full";
                } else {
                    notice = "chest_deposit";
                }
            } else {
                notice = "chest_unreachable";
            }
        } else if (this.waitingForOthers) {
            notice = "waiting";
        }
        if (!notice.equals(this.getNotice())) {
            this.setNotice(notice);
        }
    }

    protected void travelToSite(ExcavationOrder order) {
        Vec3 guard = Vec3.atBottomCenterOf(order.getGuardPos());
        double distance = Math.sqrt(this.distanceToSqr(guard));
        if (distance < this.siteBestDistance - 1.0D) {
            this.siteBestDistance = distance;
            this.siteStuckTicks = 0;
        } else if (++this.siteStuckTicks >= SITE_STUCK_TICKS) {
            this.resetSiteTravel();
            if (this.teleportToSite(order)) {
                return;
            }
        }
        if (this.getNavigation().isDone() || this.tickCount % 20 == 0) {
            this.moveExcavator(order.route(this, guard), 1.0D);
        }
    }

    public void setLongPathing(boolean longPathing) {
        if (this.getNavigation() instanceof ExcavatorNavigation navigation) {
            navigation.setLongRange(longPathing);
        }
    }

    protected void resetSiteTravel() {
        this.siteStuckTicks = 0;
        this.siteBestDistance = Double.MAX_VALUE;
    }

    protected boolean teleportToSite(ExcavationOrder order) {
        if (this.teleportNear(order.getGuardPos(), 2)) {
            if (!this.excavationStanceChanged()) {
                this.updateExcavationGuard(order);
            }
            return true;
        }
        return false;
    }

    public boolean teleportNear(BlockPos target, int radius) {
        List<BlockPos> spots = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(target.offset(-radius, -1, -radius), target.offset(radius, 1, radius))) {
            spots.add(pos.immutable());
        }
        spots.sort(Comparator.comparingDouble(pos -> pos.distSqr(target)));
        for (BlockPos pos : spots) {
            if (this.canStandAt(pos)) {
                net.minecraftforge.event.entity.EntityTeleportEvent.EnderEntity event = net.minecraftforge.event.ForgeEventFactory.onEnderTeleport(this, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
                if (event.isCanceled()) {
                    return false;
                }
                this.teleportTo(event.getTargetX(), event.getTargetY(), event.getTargetZ());
                this.teleportHits();
                this.getNavigation().stop();
                this.excavationWaypoint = null;
                return true;
            }
        }
        return false;
    }

    protected boolean canStandAt(BlockPos pos) {
        BlockPos below = pos.below();
        if (!this.level.getBlockState(below).isFaceSturdy(this.level, below, Direction.UP)) {
            return false;
        }
        AABB box = this.getDimensions(this.getPose()).makeBoundingBox(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        return this.level.noCollision(this, box) && !this.level.containsAnyLiquid(box);
    }

    protected void joinExcavation(ExcavationOrder order) {
        this.clearPatrol();
        this.setWandering(false);
        this.setStaying(false);
        this.excavationTripPos = null;
        this.excavationWaypoint = null;
        this.returnOrder = null;
        this.returnChest = null;
        this.returnFollow = false;
        this.excavationGuardPos = order.getGuardPos();
        this.setBoundPos(this.excavationGuardPos);
        this.setFinishReport(null);
        this.setNotice("");
        this.depositCooldown = 0;
        this.pickaxeCooldown = 0;
        this.torchCooldown = 0;
    }

    protected void joinLeaderExcavation() {
        if (this.getLeader() instanceof ExcavatorServant leader
                && leader.excavation != null
                && leader.excavation.getDimension() == this.level.dimension()) {
            if (this.excavation != null) {
                this.excavation.releaseAll(this.level);
                this.excavation = null;
            }
            this.helpingExcavation = true;
            this.joinExcavation(leader.excavation);
        }
    }

    public int startExcavation(ExcavationOrder order) {
        if (this.excavation != null) {
            this.excavation.releaseAll(this.level);
        }
        this.torchRunner = -1;
        this.torchStartCheck = usesTorches(order);
        this.torchStartTicks = 0;
        this.helpingExcavation = false;
        this.excavation = order;
        this.joinExcavation(order);
        int followers = 0;
        if (this.isLeader()) {
            for (ExcavatorServant follower : this.level.getEntitiesOfClass(ExcavatorServant.class, this.getBoundingBox().inflate(32.0D),
                    excavator -> excavator != this && excavator.isAlive() && excavator.getLeader() == this)) {
                if (follower.excavation != null) {
                    follower.excavation.releaseAll(this.level);
                    follower.excavation = null;
                }
                follower.helpingExcavation = true;
                follower.joinExcavation(order);
                ++followers;
            }
        }
        this.updateGroupTorches();
        return followers;
    }

    public void stopExcavation(@Nullable String messageKey) {
        if (this.excavation != null) {
            this.excavation.releaseAll(this.level);
            this.excavation = null;
        }
        this.excavationGuardPos = null;
        this.excavationTripPos = null;
        this.excavationWaypoint = null;

        this.setMining(false);
        this.getNavigation().stop();
        if (messageKey != null) {
            this.setFinishReport(messageKey);
            this.setNotice("report");
        } else {
            this.setNotice("");
        }
    }

    protected void stopHelping(boolean followLeader) {
        ExcavationOrder order = this.getActiveExcavation();
        if (order != null) {
            order.release(this);
        }
        this.helpingExcavation = false;
        this.excavationGuardPos = null;
        this.excavationTripPos = null;
        this.excavationWaypoint = null;
        this.setNotice("");
        this.setMining(false);
        this.getNavigation().stop();
        if (followLeader) {
            this.setFollowing();
        }
    }

    public float getExcavateSpeed(BlockState state, BlockGetter level, BlockPos pos) {
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0F) {
            return 0.0F;
        } else if (hardness == 0.0F) {
            return 1.0F;
        }
        ItemStack tool = this.getMainHandItem();
        float speed = tool.isEmpty() ? 1.0F : tool.getDestroySpeed(state);
        if (speed > 1.0F) {
            int efficiency = EnchantmentHelper.getBlockEfficiency(this);
            if (efficiency > 0) {
                speed += (float) (efficiency * efficiency + 1);
            }
        }
        if (MobEffectUtil.hasDigSpeed(this)) {
            speed *= 1.0F + (float) (MobEffectUtil.getDigSpeedAmplification(this) + 1) * 0.2F;
        }
        MobEffectInstance fatigue = this.getEffect(MobEffects.DIG_SLOWDOWN);
        if (fatigue != null) {
            speed *= switch (fatigue.getAmplifier()) {
                case 0 -> 0.3F;
                case 1 -> 0.09F;
                case 2 -> 0.0027F;
                default -> 8.1E-4F;
            };
        }
        if (this.isEyeInFluidType(ForgeMod.WATER_TYPE.get()) && !EnchantmentHelper.hasAquaAffinity(this)) {
            speed /= 5.0F;
        }
        boolean canHarvest = !state.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(state);
        return speed / hardness / (canHarvest ? 30.0F : 100.0F);
    }

    public int getMineDelay() {
        return this.mineDelay;
    }

    public void startMineDelay() {
        this.mineDelay = MINE_DELAY;
    }

    public static boolean isTorch(ItemStack stack) {
        return stack.is(ModTags.Items.TORCHES) && !(stack.is(Items.REDSTONE_TORCH));
    }

    public boolean hasTorch() {
        for (int i = 0; i < this.getInventory().getContainerSize(); ++i) {
            if (isTorch(this.getInventory().getItem(i))) {
                return true;
            }
        }
        return false;
    }

    public boolean placeTorch(Level level, BlockPos pos) {
        for (int i = 0; i < this.getInventory().getContainerSize(); ++i) {
            ItemStack stack = this.getInventory().getItem(i);
            if (isTorch(stack) && stack.getItem() instanceof BlockItem blockItem) {
                BlockState torch = blockItem.getBlock().defaultBlockState();
                if (!torch.canSurvive(level, pos)) {
                    return false;
                }
                level.setBlock(pos, torch, 3);
                level.playSound(null, pos, torch.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0F, 1.0F);
                stack.shrink(1);
                this.getInventory().setChanged();
                this.swing(InteractionHand.MAIN_HAND);
                return true;
            }
        }
        return false;
    }

    public void restockTorches(Container container) {
        int have = 0;
        for (int i = 0; i < this.getInventory().getContainerSize(); ++i) {
            ItemStack stack = this.getInventory().getItem(i);
            if (isTorch(stack)) {
                have += stack.getCount();
            }
        }
        for (int i = 0; i < container.getContainerSize() && have < TORCH_STOCK; ++i) {
            ItemStack stack = container.getItem(i);
            if (isTorch(stack)) {
                ItemStack taken = stack.split(Math.min(stack.getCount(), TORCH_STOCK - have));
                ItemStack remainder = this.getInventory().addItem(taken);
                have += taken.getCount() - remainder.getCount();
                if (!remainder.isEmpty()) {
                    stack.grow(remainder.getCount());
                    break;
                }
            }
        }
        container.setChanged();
    }

    public int countTorches() {
        int count = 0;
        for (int i = 0; i < this.getInventory().getContainerSize(); ++i) {
            ItemStack stack = this.getInventory().getItem(i);
            if (isTorch(stack)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public static boolean usesTorches(@Nullable ExcavationOrder order) {
        return order instanceof ExcavatorTunnelGoal || order instanceof ExcavatorQuarryGoal;
    }

    @Nullable
    public ExcavatorServant getExcavationHolder() {
        if (this.excavation != null) {
            return this;
        }
        if (this.helpingExcavation && this.getLeader() instanceof ExcavatorServant leader && leader.excavation != null) {
            return leader;
        }
        return null;
    }

    public void updateGroupTorches() {
        if (this.excavation == null) {
            this.groupTorches = 0;
            return;
        }
        int count = this.countTorches();
        for (ExcavatorServant member : this.level.getEntitiesOfClass(ExcavatorServant.class, this.getBoundingBox().inflate(64.0D),
                excavator -> excavator != this && excavator.isAlive() && excavator.getActiveExcavation() == this.excavation)) {
            count += member.countTorches();
        }
        this.groupTorches = count;
    }

    protected void torchHolderTick() {
        if (this.tickCount % 20 == 0) {
            this.updateGroupTorches();
            if (this.torchRunner != -1) {
                if (!(this.level.getEntity(this.torchRunner) instanceof ExcavatorServant runner)
                        || !runner.isAlive()
                        || runner.getActiveExcavation() != this.excavation) {
                    this.torchRunner = -1;
                }
            }
        }
        if (this.torchStartCheck && this.torchRunner == -1 && ++this.torchStartTicks > 100) {
            this.torchStartCheck = false;
        }
    }

    protected boolean wantsTorchTrip() {
        ExcavatorServant servant = this.getExcavationHolder();
        if (servant == null || this.torchCooldown > 0 || !usesTorches(servant.excavation) || this.countTorches() >= TORCH_STOCK) {
            return false;
        }
        if (servant.torchRunner != -1 && servant.torchRunner != this.getId()) {
            return false;
        }
        return servant.torchStartCheck ? servant.groupTorches < TORCH_STOCK : servant.groupTorches <= 0;
    }

    @Nullable
    public BlockPos findTorchChest() {
        if (this.getChestPos() != null && this.getChestLevel() == this.level.dimension()) {
            Container container = getContainer(this.level, this.getChestPos());
            if (container != null && container.hasAnyMatching(ExcavatorServant::isTorch)) {
                return this.getChestPos();
            }
        }
        return null;
    }

    protected boolean shouldStore(ItemStack stack) {
        return this.validLootToStore(stack) && !isTorch(stack);
    }

    public void excavateBlock(BlockPos pos, BlockState state) {
        if (this.level instanceof ServerLevel serverLevel) {
            this.resetBreakProgress();
            ItemStack tool = this.getMainHandItem();
            boolean canHarvest = !state.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(state);
            if (canHarvest) {
                BlockEntity blockEntity = state.hasBlockEntity() ? serverLevel.getBlockEntity(pos) : null;
                for (ItemStack drop : Block.getDrops(state, serverLevel, pos, blockEntity, this, tool)) {
                    ItemStack remainder = this.getInventory().addItem(drop);
                    if (!remainder.isEmpty()) {
                        Block.popResource(serverLevel, pos, remainder);
                    }
                }
                state.spawnAfterBreak(serverLevel, pos, tool, false);
                int fortune = EnchantmentHelper.getTagEnchantmentLevel(Enchantments.BLOCK_FORTUNE, tool);
                int silk = EnchantmentHelper.getTagEnchantmentLevel(Enchantments.SILK_TOUCH, tool);
                int exp = state.getExpDrop(serverLevel, serverLevel.getRandom(), pos, fortune, silk);
                if (exp > 0) {
                    if (this.getTrueOwner() instanceof Player player && CuriosFinder.hasCurio(player, ModItems.RING_OF_THIRST.get())) {
                        int i = ItemHelper.repairPlayerItems(player, exp);
                        if (i > 0) {
                            player.giveExperiencePoints(i);
                        }
                    } else {
                        state.getBlock().popExperience(serverLevel, pos, exp);
                    }
                }
            }
            if (serverLevel.destroyBlock(pos, false, this)) {
                if (!tool.isEmpty() && tool.isDamageableItem() && state.getDestroySpeed(serverLevel, pos) != 0.0F) {
                    ItemHelper.hurtAndBreak(tool, 1, this);
                }
            }
        }
    }

    public boolean hasBoundChest() {
        return (this.getDumpChestPos() != null && this.getDumpChestLevel() == this.level.dimension())
                || (this.getChestPos() != null && this.getChestLevel() == this.level.dimension());
    }

    @Nullable
    public BlockPos findDepositChest() {
        if (this.getDumpChestPos() != null && this.getDumpChestLevel() == this.level.dimension()) {
            Container container = getContainer(this.level, this.getDumpChestPos());
            if (container != null && this.hasRoomFor(container)) {
                return this.getDumpChestPos();
            }
        }
        if (this.getChestPos() != null && this.getChestLevel() == this.level.dimension()) {
            Container container = getContainer(this.level, this.getChestPos());
            if (container != null && this.hasRoomFor(container)) {
                return this.getChestPos();
            }
        }
        return null;
    }

    @Nullable
    public BlockPos findPickaxeChest() {
        if (this.getChestPos() != null && this.getChestLevel() == this.level.dimension()) {
            Container container = getContainer(this.level, this.getChestPos());
            if (container != null && this.findPickaxeSlot(container) >= 0) {
                return this.getChestPos();
            }
        }
        return null;
    }

    public int findPickaxeSlot(Container container) {
        int best = -1;
        int bestDurability = -1;
        for (int i = 0; i < container.getContainerSize(); ++i) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty() && this.isMainWeapon(stack)) {
                int durability = stack.isDamageableItem() ? stack.getMaxDamage() - stack.getDamageValue() : Integer.MAX_VALUE;
                if (durability > bestDurability) {
                    bestDurability = durability;
                    best = i;
                }
            }
        }
        return best;
    }

    public boolean takePickaxeFrom(Container container) {
        int slot = this.findPickaxeSlot(container);
        if (slot >= 0) {
            ItemStack pickaxe = container.removeItem(slot, 1);
            container.setChanged();
            ItemStack old = this.getMainHandItem();
            if (!old.isEmpty()) {
                ItemStack remainder = HopperBlockEntity.addItem(null, container, old.copy(), null);
                if (!remainder.isEmpty()) {
                    this.spawnAtLocation(remainder);
                }
            }
            this.setItemSlot(EquipmentSlot.MAINHAND, pickaxe);
            this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
            return true;
        }
        return false;
    }

    @Nullable
    public static Container getContainer(Level level, BlockPos pos) {
        if (level.isLoaded(pos)) {
            BlockState blockState = level.getBlockState(pos);
            if (blockState.getBlock() instanceof ChestBlock chestBlock) {
                return ChestBlock.getContainer(chestBlock, blockState, level, pos, true);
            }
            return level.getBlockEntity(pos) instanceof Container container ? container : null;
        }
        return null;
    }

    protected boolean hasRoomFor(Container container) {
        for (ItemStack stack : this.itemsInInv(this::shouldStore)) {
            for (int i = 0; i < container.getContainerSize(); ++i) {
                ItemStack containerItem = container.getItem(i);
                if (containerItem.isEmpty()) {
                    return true;
                }
                if (ItemStack.isSameItemSameTags(containerItem, stack) && containerItem.getCount() < Math.min(containerItem.getMaxStackSize(), container.getMaxStackSize())) {
                    return true;
                }
            }
        }
        return false;
    }

    public void depositInto(Container container) {
        for (int i = 0; i < this.getInventory().getContainerSize(); ++i) {
            ItemStack stack = this.getInventory().getItem(i);
            if (this.shouldStore(stack)) {
                ItemStack remainder = HopperBlockEntity.addItem(null, container, stack, null);
                this.getInventory().setItem(i, remainder);
            }
        }
        container.setChanged();
        this.restockTorches(container);
    }

    public Vec3 getCandleTipPos(float partialTicks) {
        float bodyYaw = Mth.rotLerp(partialTicks, this.yBodyRotO, this.yBodyRot);
        float headYaw = Mth.rotLerp(partialTicks, this.yHeadRotO, this.yHeadRot);
        float headXRot;
        float headYRot;
        float headZRot;
        if (this.cantDo > 0) {
            float ageInTicks = this.tickCount + partialTicks;
            headXRot = 0.4F;
            headYRot = 0.0F;
            headZRot = 0.3F * Mth.sin(0.45F * ageInTicks);
        } else {
            headXRot = this.getViewXRot(partialTicks) * Mth.DEG_TO_RAD;
            headYRot = Mth.wrapDegrees(headYaw - bodyYaw) * Mth.DEG_TO_RAD;
            headZRot = 0.0F;
        }

        double x = 0.0D;
        double y = -15.0D / 16.0D;
        double z = -5.0D / 16.0D;

        double cos = Mth.cos(headXRot);
        double sin = Mth.sin(headXRot);
        double y1 = y * cos - z * sin;
        double z1 = y * sin + z * cos;
        y = y1;
        z = z1;

        cos = Mth.cos(headYRot);
        sin = Mth.sin(headYRot);
        double x1 = x * cos + z * sin;
        z1 = -x * sin + z * cos;
        x = x1;
        z = z1;

        cos = Mth.cos(headZRot);
        sin = Mth.sin(headZRot);
        x1 = x * cos - y * sin;
        y1 = x * sin + y * cos;
        x = x1;
        y = y1;

        float modelScale = 0.9375F;
        x = -x * modelScale;
        y = -(y - 1.501D) * modelScale;
        z = z * modelScale;

        float bodyRot = (180.0F - bodyYaw) * Mth.DEG_TO_RAD;
        cos = Mth.cos(bodyRot);
        sin = Mth.sin(bodyRot);
        double worldX = x * cos + z * sin;
        double worldZ = -x * sin + z * cos;

        Vec3 origin = partialTicks >= 1.0F ? this.position() : this.getPosition(partialTicks);
        return origin.add(worldX, y, worldZ);
    }

    @Override
    public boolean isMainWeapon(ItemStack itemStack) {
        return itemStack.getItem() instanceof PickaxeItem || itemStack.is(ItemTags.PICKAXES) || itemStack.is(ModTags.Items.EXCAVATOR_WEAPONS);
    }

    public static boolean isBlockBreakable(BlockState state, BlockGetter level, BlockPos pos, Entity destroyer) {
        return !state.isAir() && state.getDestroySpeed(level, pos) >= 0.0F && !(state.getBlock() instanceof LiquidBlock) && state.getBlock().canEntityDestroy(state, level, pos, destroyer);
    }

    public static void blockLiquids(ExcavatorServant servant, BlockPos pos, Level level) {
        for (Direction direction : Direction.values()) {
            BlockPos relative = pos.relative(direction);
            FluidState state = level.getFluidState(relative);
            if (state != Fluids.EMPTY.defaultFluidState() && state.isSource() && level.getBlockState(relative).canBeReplaced()) {
                stoneUp(servant, relative, level);
            }
        }
    }

    public static void stoneUp(ExcavatorServant servant, BlockPos pos, Level level) {
        level.setBlock(pos, servant.getLandingBlock(), 3);
    }

    public void useExcavationPlan(Player player, ItemStack stack) {
        GlobalPos globalPos = ExcavationPlan.getPosition(stack);
        if (globalPos == null) {
            player.displayClientMessage(Component.translatable("info.goety.excavate.no_plan"), true);
        } else if (globalPos.dimension() != this.level.dimension()) {
            player.displayClientMessage(Component.translatable("info.goety.excavate.wrong_dimension"), true);
        } else if (globalPos.pos().distToCenterSqr(this.position()) > Mth.square(256.0F)) {
            player.displayClientMessage(Component.translatable("info.goety.excavate.too_far"), true);
        } else if (this.getLeader() != null) {
            player.displayClientMessage(Component.translatable("info.goety.excavate.follower", this.getDisplayName(), this.getLeader().getDisplayName()), true);
        } else if (!this.isLeader() && !this.hasPickaxe()) {
            player.displayClientMessage(Component.translatable("info.goety.excavate.no_pickaxe", this.getDisplayName()), true);
        } else {
            ExcavationOrder order = ExcavationOrder.fromPlan(stack, this.getDirection());
            if (order == null) {
                player.displayClientMessage(Component.translatable("info.goety.excavate.no_plan"), true);
            } else {
                ExcavationOrder.FinishReason reason = order.checkStart(this.level, this);
                if (reason != null) {
                    player.displayClientMessage(Component.translatable(reason.getDeniedKey(), this.getDisplayName()), true);
                } else {
                    int followers = this.startExcavation(order);
                    if (followers > 0) {
                        player.displayClientMessage(Component.translatable("info.goety.excavate.start_group", this.getDisplayName(), followers), true);
                    } else {
                        player.displayClientMessage(Component.translatable("info.goety.excavate.start", this.getDisplayName()), true);
                    }
                    this.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F);
                    this.playSound(this.getCelebrateSound(), 1.0F, 1.0F);
                }
            }
        }
    }

    public InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        ItemStack itemstack2 = this.getMainHandItem();
        if (this.getTrueOwner() != null && pPlayer == this.getTrueOwner()) {
            if (this.getNotice().equals("report")) {
                if (!this.level.isClientSide) {
                    if (this.getFinishReport() != null) {
                        pPlayer.displayClientMessage(Component.translatable(this.getFinishReport(), this.getDisplayName()), true);
                    }
                }
                this.setFinishReport(null);
                this.setNotice("");
                return InteractionResult.SUCCESS;
            }
            if (itemstack.getItem() instanceof ExcavationPlan) {
                if (!this.level.isClientSide) {
                    this.useExcavationPlan(pPlayer, itemstack);
                }
                return InteractionResult.sidedSuccess(this.level.isClientSide);
            }
            if (!(pPlayer.getOffhandItem().getItem() instanceof IWand)) {
                if (this.isMainWeapon(itemstack)) {
                    this.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
                    this.setItemSlot(EquipmentSlot.MAINHAND, itemstack.copy());
                    this.dropEquipment(EquipmentSlot.MAINHAND, itemstack2);
                    this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
                    for (int i = 0; i < 7; ++i) {
                        double d0 = this.random.nextGaussian() * 0.02D;
                        double d1 = this.random.nextGaussian() * 0.02D;
                        double d2 = this.random.nextGaussian() * 0.02D;
                        this.level.addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), d0, d1, d2);
                    }
                    if (!pPlayer.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return super.mobInteract(pPlayer, pHand);
    }

    @Override
    public void handleEntityEvent(byte p_35391_) {
        if (p_35391_ == 101) {
            this.addParticlesAroundSelf(ParticleTypes.ANGRY_VILLAGER);
        } else if (p_35391_ == 102) {
            this.addParticlesAroundSelf(ParticleTypes.HAPPY_VILLAGER);
        } else {
            super.handleEntityEvent(p_35391_);
        }
    }

    static class ExcavatorNavigation extends GroundPathNavigation {
        private boolean longRange;
        @Nullable
        private Set<BlockPos> lastLongTargets;
        private int lastLongPathTick;

        public ExcavatorNavigation(Mob mob, Level level) {
            super(mob, level);
        }

        public void setLongRange(boolean longRange) {
            if (this.longRange != longRange) {
                this.longRange = longRange;
                this.setMaxVisitedNodesMultiplier(longRange ? LONG_PATH_NODES : 1.0F);
            }
        }

        @Nullable
        @Override
        protected Path createPath(@NotNull Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int accuracy) {
            if (this.longRange) {
                if (targets.equals(this.lastLongTargets) && this.mob.tickCount - this.lastLongPathTick < 10) {
                    return this.path != null && !this.path.isDone() ? this.path : null;
                }
                this.lastLongTargets = Set.copyOf(targets);
                this.lastLongPathTick = this.mob.tickCount;
                return this.createPath(targets, regionOffset, offsetUpward, accuracy, LONG_PATH_RANGE);
            }
            return super.createPath(targets, regionOffset, offsetUpward, accuracy);
        }

        @Override
        protected @NotNull PathFinder createPathFinder(int maxVisitedNodes) {
            this.nodeEvaluator = new ExcavatorNodeEvaluator();
            this.nodeEvaluator.setCanPassDoors(true);
            return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
        }
    }

    static class ExcavatorNodeEvaluator extends WalkNodeEvaluator {

        @Override
        protected boolean isDiagonalValid(@NotNull Node node, @Nullable Node xNode, @Nullable Node zNode, @Nullable Node diagonal) {
            if (xNode == null || zNode == null || diagonal == null) {
                return false;
            }
            return super.isDiagonalValid(node, xNode, zNode, diagonal)
                    && xNode.y >= node.y
                    && zNode.y >= node.y
                    && diagonal.y == node.y;
        }
    }

    static class ExcavateGoal extends Goal {
        private final ExcavatorServant excavator;
        @Nullable
        private ExcavationOrder order;
        public Vec3 prevLoc = Vec3.ZERO;

        public ExcavateGoal(ExcavatorServant excavator) {
            this.excavator = excavator;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        protected boolean canWork() {
            return this.excavator.isExcavating()
                    && this.excavator.getTarget() == null
                    && !this.excavator.isCommanded()
                    && !this.excavator.isPassenger()
                    && this.excavator.hasPickaxe()
                    && !this.excavator.inventoryFull();
        }

        @Override
        public boolean canUse() {
            return this.canWork();
        }

        @Override
        public boolean canContinueToUse() {
            return this.canWork() && this.excavator.getActiveExcavation() == this.order;
        }

        @Override
        public void start() {
            this.order = this.excavator.getActiveExcavation();
            this.excavator.resetSiteTravel();
            this.prevLoc = this.excavator.position();
        }

        @Override
        public void stop() {
            if (this.order != null) {
                this.order.release(this.excavator);
            }
            this.order = null;
            this.excavator.resetSiteTravel();
            this.excavator.workStuckTicks = 0;
            this.excavator.setLongPathing(false);
            this.excavator.waitingForOthers = false;
            this.prevLoc = Vec3.ZERO;
            this.excavator.setMining(false);
            this.excavator.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.order == null) {
                return;
            }
            if (!this.order.isAtSite(this.excavator)) {
                this.order.release(this.excavator);
                this.excavator.setMining(false);
                this.excavator.waitingForOthers = false;
                this.excavator.setLongPathing(true);
                this.excavator.travelToSite(this.order);
                return;
            }
            this.excavator.setLongPathing(false);
            this.excavator.resetSiteTravel();
            boolean isNearPrevLoc = false;
            if (this.prevLoc.distanceTo(this.excavator.position()) >= 5.0F) {
                this.prevLoc = this.excavator.position();
            } else {
                isNearPrevLoc = true;
            }
            boolean working = this.order.goalTick(this.excavator);
            if (working && !this.excavator.isMining() && isNearPrevLoc) {
                if (++this.excavator.workStuckTicks >= WORK_STUCK_TICKS) {
                    this.excavator.workStuckTicks = 0;
                    this.order.release(this.excavator);
                    this.excavator.teleportToSite(this.order);
                    return;
                }
            } else {
                this.excavator.workStuckTicks = 0;
            }
            this.excavator.waitingForOthers = !working && this.order.hasOtherClaims(this.excavator);
            if (!working) {
                BlockPos guardPos = this.order.getGuardPos();
                if (this.excavator.distanceToSqr(Vec3.atBottomCenterOf(guardPos)) > 16.0D) {
                    if (this.excavator.getNavigation().isDone() || this.excavator.tickCount % 20 == 0) {
                        Vec3 next = this.order.route(this.excavator, Vec3.atBottomCenterOf(guardPos));
                        this.excavator.moveExcavator(next, 1.0D);
                    }
                }
            }
        }
    }

    abstract static class ExcavatorChestTripGoal extends Goal {
        protected final ExcavatorServant excavator;
        @Nullable
        protected BlockPos chestPos;
        private double bestDistance;
        private int stuckTime;
        private int openTime;

        public ExcavatorChestTripGoal(ExcavatorServant excavator) {
            this.excavator = excavator;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        protected boolean canWork() {
            return this.excavator.isExcavating()
                    && this.excavator.getTarget() == null
                    && !this.excavator.isCommanded()
                    && !this.excavator.isPassenger();
        }

        protected abstract boolean wantsTrip();

        @Nullable
        protected abstract BlockPos findChest();

        protected abstract void interact(Container container);

        protected abstract void onUnreachable();

        @Override
        public boolean canUse() {
            if (this.canWork() && this.wantsTrip()) {
                this.chestPos = this.findChest();
                return this.chestPos != null;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return this.chestPos != null && this.canWork();
        }

        @Override
        public void start() {
            this.bestDistance = Double.MAX_VALUE;
            this.stuckTime = 0;
            this.openTime = 0;
            this.excavator.setMining(false);
            this.excavator.setLongPathing(true);
            this.excavator.setExcavationTrip(this.chestPos);
        }

        @Override
        public void stop() {
            if (this.chestPos != null && this.openTime > 0) {
                this.toggleChest(this.chestPos, false);
            }
            this.chestPos = null;
            this.openTime = 0;
            this.excavator.getNavigation().stop();
            this.excavator.setLongPathing(false);
            this.excavator.setExcavationTrip(null);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (this.chestPos == null) {
                return;
            }
            Vec3 center = Vec3.atCenterOf(this.chestPos);
            this.excavator.getLookControl().setLookAt(center);
            double distance = this.excavator.distanceToSqr(center);
            if (distance <= 6.25D) {
                this.excavator.getNavigation().stop();
                Container container = getContainer(this.excavator.level, this.chestPos);
                if (container == null) {
                    this.chestPos = null;
                    return;
                }
                if (this.openTime == 0) {
                    this.toggleChest(this.chestPos, true);
                }
                if (++this.openTime >= 10) {
                    this.interact(container);
                    this.toggleChest(this.chestPos, false);
                    this.openTime = 0;
                    this.chestPos = null;
                }
            } else {
                if (distance < this.bestDistance - 0.25D) {
                    this.bestDistance = distance;
                    this.stuckTime = 0;
                } else if (++this.stuckTime > SITE_STUCK_TICKS) {
                    if (this.excavator.teleportNear(this.chestPos, 1)) {
                        this.bestDistance = Double.MAX_VALUE;
                        this.stuckTime = 0;
                        return;
                    }
                    this.onUnreachable();
                    this.chestPos = null;
                    return;
                }
                if (this.excavator.getNavigation().isDone()) {
                    ExcavationOrder order = this.excavator.getRoutingOrder();
                    Vec3 next = order != null ? order.route(this.excavator, center) : center;
                    this.excavator.moveExcavator(next, 0.75D);
                }
            }
        }

        protected void toggleChest(BlockPos pos, boolean open) {
            Level level = this.excavator.level;
            BlockState state = level.getBlockState(pos);
            if (level.getBlockEntity(pos) instanceof ChestBlockEntity) {
                level.blockEvent(pos, state.getBlock(), 1, open ? 1 : 0);
            }
            level.playSound(null, pos, open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
        }
    }

    static class ExcavatorDepositGoal extends ExcavatorChestTripGoal {

        public ExcavatorDepositGoal(ExcavatorServant excavator) {
            super(excavator);
        }

        @Override
        protected boolean wantsTrip() {
            return this.excavator.hasPickaxe() && this.excavator.inventoryFull() && this.excavator.depositCooldown <= 0;
        }

        @Nullable
        @Override
        protected BlockPos findChest() {
            return this.excavator.findDepositChest();
        }

        @Override
        protected void interact(Container container) {
            this.excavator.depositInto(container);
        }

        @Override
        protected void onUnreachable() {
            this.excavator.depositCooldown = 600;
            this.excavator.level.broadcastEntityEvent(this.excavator, (byte) 101);
        }
    }

    static class ExcavatorFetchPickaxeGoal extends ExcavatorChestTripGoal {

        public ExcavatorFetchPickaxeGoal(ExcavatorServant excavator) {
            super(excavator);
        }

        protected boolean canWork() {
            return this.excavator.getTarget() == null
                    && !this.excavator.isCommanded()
                    && !this.excavator.isPassenger();
        }

        @Override
        protected boolean wantsTrip() {
            return !this.excavator.hasPickaxe() && this.excavator.pickaxeCooldown <= 0;
        }

        @Nullable
        @Override
        protected BlockPos findChest() {
            return this.excavator.findPickaxeChest();
        }

        @Override
        protected void interact(Container container) {
            if (this.excavator.inventoryFull()) {
                this.excavator.depositInto(container);
            }
            this.excavator.takePickaxeFrom(container);
            this.excavator.restockTorches(container);
        }

        @Override
        protected void onUnreachable() {
            this.excavator.pickaxeCooldown = 600;
            this.excavator.level.broadcastEntityEvent(this.excavator, (byte) 101);
        }
    }

    static class ExcavatorStockUpTorchesGoal extends ExcavatorChestTripGoal {

        public ExcavatorStockUpTorchesGoal(ExcavatorServant excavator) {
            super(excavator);
        }

        @Override
        protected boolean wantsTrip() {
            return this.excavator.wantsTorchTrip();
        }

        @Override
        public void start() {
            super.start();
            ExcavatorServant servant = this.excavator.getExcavationHolder();
            if (servant != null) {
                servant.torchRunner = this.excavator.getId();
            }
        }

        @Override
        public void stop() {
            super.stop();
            ExcavatorServant servant = this.excavator.getExcavationHolder();
            if (servant != null) {
                if (servant.torchRunner == this.excavator.getId()) {
                    servant.torchRunner = -1;
                }
                servant.updateGroupTorches();
            }
        }

        @Nullable
        @Override
        protected BlockPos findChest() {
            return this.excavator.findTorchChest();
        }

        @Override
        protected void interact(Container container) {
            if (this.excavator.inventoryFull()) {
                this.excavator.depositInto(container);
            }
            this.excavator.restockTorches(container);
            ExcavatorServant servant = this.excavator.getExcavationHolder();
            if (servant != null) {
                servant.torchStartCheck = false;
            }
            if (this.excavator.countTorches() <= 0) {
                this.excavator.torchCooldown = 1200;
            }
        }

        @Override
        protected void onUnreachable() {
            this.excavator.torchCooldown = 1200;
            this.excavator.level.broadcastEntityEvent(this.excavator, (byte) 101);
        }
    }

    static class ExcavatorReturnGoal extends ExcavatorChestTripGoal {

        public ExcavatorReturnGoal(ExcavatorServant excavator) {
            super(excavator);
        }

        @Override
        protected boolean canWork() {
            return this.excavator.isReturningFromExcavation()
                    && this.excavator.getTarget() == null
                    && !this.excavator.isCommanded()
                    && !this.excavator.isPassenger();
        }

        @Override
        protected boolean wantsTrip() {
            return true;
        }

        @Nullable
        @Override
        protected BlockPos findChest() {
            BlockPos chest = this.excavator.returnChest;
            if (chest != null && getContainer(this.excavator.level, chest) == null) {
                this.excavator.finishReturn();
                return null;
            }
            return chest;
        }

        @Override
        protected void interact(Container container) {
            this.excavator.depositInto(container);
            this.excavator.finishReturn();
        }

        @Override
        protected void onUnreachable() {
            this.excavator.finishReturn();
        }
    }

    static class ExcavatorBreakDoorGoal extends BreakDoorGoal {
        public ExcavatorBreakDoorGoal(Mob p_34112_) {
            super(p_34112_, 6, VindicatorServant.DOOR_BREAKING_PREDICATE);
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        public boolean canContinueToUse() {
            ExcavatorServant excavator = (ExcavatorServant)this.mob;
            return excavator.isRaiding() && super.canContinueToUse();
        }

        public boolean canUse() {
            ExcavatorServant excavator = (ExcavatorServant)this.mob;
            return excavator.isRaiding() && excavator.getRandom().nextInt(reducedTickDelay(10)) == 0 && super.canUse();
        }

        public void start() {
            super.start();
            this.mob.setNoActionTime(0);
        }
    }
}
