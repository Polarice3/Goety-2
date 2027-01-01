package com.Polarice3.Goety.common.entities.hostile.illagers;

import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.entities.ally.illager.raider.RaiderServant;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.MobUtil;
import com.google.common.collect.Maps;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.Map;

public class Conquillager extends HuntingIllagerEntity implements CrossbowAttackMob {
    private static final EntityDataAccessor<Boolean> IS_CHARGING_CROSSBOW = SynchedEntityData.defineId(Conquillager.class, EntityDataSerializers.BOOLEAN);

    public Conquillager(EntityType<? extends Conquillager> p_i48556_1_, Level p_i48556_2_) {
        super(p_i48556_1_, p_i48556_2_);
        this.xpReward = 20;
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new IllagerCrossbowGoal<>(this, 1.0D, 16.0F));
    }

    public static AttributeSupplier.Builder setCustomAttributes(){
        return Mob.createMobAttributes()
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.MAX_HEALTH, AttributesConfig.ConquillagerHealth.get())
                .add(Attributes.ARMOR, AttributesConfig.ConquillagerArmor.get())
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D);
    }

    public void setConfigurableAttributes(){
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.ConquillagerHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.ConquillagerArmor.get());
    }

    public void tick() {
        super.tick();
        for (LivingEntity entity : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0D), EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
            if (entity.isAlive() && !(entity instanceof PatrollingMonster) && !(entity instanceof RaiderServant) && entity.getMobType() != MobType.UNDEAD) {
                if (this.tickCount % 100 == 0 && this.getRandom().nextInt(20) == 0) {
                    entity.addEffect(new MobEffectInstance(GoetyEffects.ILLAGUE.get(), 2000, 0, false, false));
                }
            }
        }
        if (this.level.isClientSide) {
            if (this.tickCount % 20 == 0){
                for(int i = 0; i < 8; ++i) {
                    this.level.addParticle(ModParticleTypes.PLAGUE_EFFECT.get(), this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0.0D, 0.5D, 0.0D);
                }
            }
        }
    }

    public void pickUpItem(ItemEntity pItemEntity) {
        if (!(pItemEntity.getItem().getItem() instanceof TieredItem)){
            super.pickUpItem(pItemEntity);
        }
    }

    @Override
    protected SoundEvent getCastingSoundEvent() {
        return null;
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(IS_CHARGING_CROSSBOW, false);
    }

    public boolean canFireProjectileWeapon(ProjectileWeaponItem p_230280_1_) {
        return p_230280_1_ == Items.CROSSBOW;
    }

    public boolean isChargingCrossbow() {
        return this.entityData.get(IS_CHARGING_CROSSBOW);
    }

    public void setChargingCrossbow(boolean pIsCharging) {
        this.entityData.set(IS_CHARGING_CROSSBOW, pIsCharging);
    }

    public void onCrossbowAttackPerformed() {
        this.noActionTime = 0;
    }

    public IllagerArmPose getArmPose() {
        if (this.isChargingCrossbow()) {
            return IllagerArmPose.CROSSBOW_CHARGE;
        } else if (this.isHolding(item -> item.getItem() instanceof CrossbowItem)) {
            return IllagerArmPose.CROSSBOW_HOLD;
        } else {
            return this.isAggressive() ? IllagerArmPose.ATTACKING : IllagerArmPose.NEUTRAL;
        }
    }

    public float getWalkTargetValue(BlockPos pPos, LevelReader pLevel) {
        BlockState blockstate = pLevel.getBlockState(pPos.below());
        return !blockstate.is(Blocks.GRASS_BLOCK) && !blockstate.is(Blocks.SAND) ? 0.5F - pLevel.getPathfindingCostFromLightLevels(pPos) : 10.0F;
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_33282_, DifficultyInstance p_33283_, MobSpawnType p_33284_, @Nullable SpawnGroupData p_33285_, @Nullable CompoundTag p_33286_) {
        RandomSource randomsource = p_33282_.getRandom();
        this.populateDefaultEquipmentSlots(randomsource, p_33283_);
        this.populateDefaultEquipmentEnchantments(randomsource, p_33283_);
        if (p_33284_ == MobSpawnType.EVENT) {
            if (p_33282_.getLevel().random.nextFloat() <= 0.25F && !this.isPassenger()) {
                Trampler trampler = new Trampler(ModEntityType.TRAMPLER.get(), p_33282_.getLevel());
                trampler.finalizeSpawn(p_33282_, p_33282_.getLevel().getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.EVENT, null, null);
                trampler.setPos(this.position());
                p_33282_.getLevel().addFreshEntity(trampler);
                this.startRiding(trampler);
            }
        }
        return super.finalizeSpawn(p_33282_, p_33283_, p_33284_, p_33285_, p_33286_);
    }

    protected void populateDefaultEquipmentSlots(RandomSource randomSource, DifficultyInstance pDifficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
    }

    protected void enchantSpawnedWeapon(RandomSource randomsource, float p_241844_1_) {
        super.enchantSpawnedWeapon(randomsource, p_241844_1_);
        ItemStack itemstack = this.getMainHandItem();
        if (itemstack.getItem() instanceof CrossbowItem) {
            Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemstack);
            map.putIfAbsent(Enchantments.PIERCING, 4);
            EnchantmentHelper.setEnchantments(map, itemstack);
            this.setItemSlot(EquipmentSlot.MAINHAND, itemstack);
        }
    }

    protected SoundEvent getAmbientSound() {
        return ModSounds.CONQUILLAGER_AMBIENT.get();
    }

    protected SoundEvent getDeathSound() {
        return ModSounds.CONQUILLAGER_DEATH.get();
    }

    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return ModSounds.CONQUILLAGER_HURT.get();
    }

    public void performRangedAttack(LivingEntity pTarget, float pDistanceFactor) {
        this.performCrossbowAttack(this, 1.6F);
    }

    public void shootCrossbowProjectile(LivingEntity shooter, ItemStack itemStack, Projectile projectileEntity, float p_230284_4_) {
        this.shootCrossbowProjectile(this, shooter, projectileEntity, p_230284_4_, 1.6F);
    }

    public void performCrossbowAttack(LivingEntity shooter, float velocity) {
        InteractionHand hand = ProjectileUtil.getWeaponHoldingHand(shooter, item -> item instanceof CrossbowItem);
        ItemStack itemstack = shooter.getItemInHand(hand);
        if (shooter.isHolding(itemStack -> itemStack.getItem() instanceof CrossbowItem)) {
            CrossbowItem.performShooting(shooter.level, shooter, hand, itemstack, velocity, (float)(14 - shooter.level.getDifficulty().getId() * 4));
        }

        this.onCrossbowAttackPerformed();
    }

    public void shootCrossbowProjectile(LivingEntity shooter, LivingEntity target, Projectile projectileEntity, float p_234279_4_, float velocity) {
        double d0 = target.getX() - shooter.getX();
        double d1 = target.getY(0.5F) - shooter.getY(0.5F);
        double d2 = target.getZ() - shooter.getZ();
        Vector3f vector3f = this.getProjectileShotVector(shooter, new Vec3(d0, d1, d2), p_234279_4_);
        projectileEntity.shoot(vector3f.x(), vector3f.y(), vector3f.z(), velocity, (float)(14 - shooter.level.getDifficulty().getId() * 4));
        shooter.playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.0F / (shooter.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    public ItemStack getProjectile(ItemStack pShootable) {
        int difficulty = this.level.getCurrentDifficultyAt(this.blockPosition()).getDifficulty().getId();
        ItemStack firework = MobUtil.createFirework(difficulty * 2, DyeColor.values());
        firework.getOrCreateTagElement("Fireworks").putByte("Flight", (byte) 1);
        return firework;
    }

    public void applyRaidBuffs(int pWave, boolean p_213660_2_) {
        Raid raid = this.getCurrentRaid();
        boolean flag = this.random.nextFloat() <= raid.getEnchantOdds();
        if (flag) {
            ItemStack itemstack = new ItemStack(Items.CROSSBOW);
            Map<Enchantment, Integer> map = Maps.newHashMap();
            if (pWave > raid.getNumGroups(Difficulty.NORMAL)) {
                map.put(Enchantments.QUICK_CHARGE, 3);
            } else if (pWave > raid.getNumGroups(Difficulty.EASY)) {
                map.put(Enchantments.QUICK_CHARGE, 2);
            }

            map.put(Enchantments.MULTISHOT, 1);
            EnchantmentHelper.setEnchantments(map, itemstack);
            this.setItemSlot(EquipmentSlot.MAINHAND, itemstack);
        }

    }

    public SoundEvent getCelebrateSound() {
        return ModSounds.CONQUILLAGER_CELEBRATE.get();
    }

    //Improved codes based on @TeamAbnormal's codes: https://github.com/team-abnormals/savage-and-ravage/blob/1.20.x/src/main/java/com/teamabnormals/savage_and_ravage/common/entity/ai/goal/ImprovedCrossbowGoal.java
    public static class IllagerCrossbowGoal<T extends PathfinderMob & RangedAttackMob & CrossbowAttackMob> extends Goal {
        private static final double BLAST_RADIUS = 5.0D;
        private final T mob;
        private CrossbowState crossbowState = CrossbowState.UNCHARGED;
        private final double speedModifier;
        private final float attackRadiusSqr;
        private int seeTime;
        private int attackDelay;
        private boolean strafingRight;
        private int strafingTime;

        public IllagerCrossbowGoal(T p_i50322_1_, double p_i50322_2_, float p_i50322_4_) {
            this.mob = p_i50322_1_;
            this.speedModifier = p_i50322_2_;
            this.attackRadiusSqr = p_i50322_4_ * p_i50322_4_;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        public boolean canUse() {
            return this.isValidTarget() && this.isHoldingCrossbow();
        }

        private boolean isHoldingCrossbow() {
            return this.mob.isHolding(is -> is.getItem() instanceof CrossbowItem);
        }

        public boolean canContinueToUse() {
            return this.isValidTarget() && (this.canUse() || !this.mob.getNavigation().isDone()) && this.isHoldingCrossbow();
        }

        private boolean isValidTarget() {
            return this.mob.getTarget() != null && this.mob.getTarget().isAlive();
        }

        public void start() {
            super.start();
            this.mob.setAggressive(true);
            this.strafingTime = 0;
            this.attackDelay = 0;
            this.crossbowState = CrossbowItem.isCharged(this.getCrossbow()) ? CrossbowState.READY_TO_ATTACK : CrossbowState.UNCHARGED;
        }

        public void stop() {
            super.stop();
            this.mob.setAggressive(false);
            this.mob.setXxa(0.0F);
            if (!this.isValidTarget()) {
                this.mob.setTarget(null);
            }
            this.seeTime = 0;
            if (this.mob.isUsingItem()) {
                this.mob.stopUsingItem();
                this.mob.setChargingCrossbow(false);
            }
        }

        public boolean requiresUpdateEveryTick() {
            return true;
        }

        public void tick() {
            LivingEntity livingentity = this.mob.getTarget();
            if (livingentity != null) {
                boolean canSeeEnemy = this.mob.getSensing().hasLineOfSight(livingentity);

                if (canSeeEnemy) {
                    ++this.seeTime;
                } else {
                    this.seeTime = 0;
                }

                double distanceSq = this.mob.distanceToSqr(livingentity);
                this.mob.setXxa(0.0F);
                boolean shouldMoveTowardsEnemy = (distanceSq > (double) this.attackRadiusSqr || this.seeTime < 5) && this.attackDelay <= 0;
                boolean readyToShoot = this.crossbowState == CrossbowState.READY_TO_ATTACK && canSeeEnemy;
                boolean safeToShoot = readyToShoot && this.isSafeToShoot(livingentity);

                if (canSeeEnemy && distanceSq <= Mth.square(BLAST_RADIUS)) {
                    this.mob.getNavigation().stop();
                    this.strafe(livingentity, this.mob.isUsingItem() ? -0.5F : -1.0F, 0.0F);
                } else if (shouldMoveTowardsEnemy) {
                    double speedChange = this.isCrossbowUncharged() ? this.speedModifier : this.speedModifier * 0.5D;
                    this.mob.getNavigation().moveTo(livingentity, speedChange);
                } else {
                    this.mob.getNavigation().stop();
                    if (readyToShoot && !safeToShoot) {
                        if (++this.strafingTime >= 40) {
                            this.strafingTime = 0;
                            if (this.mob.getRandom().nextFloat() < 0.3F) {
                                this.strafingRight = !this.strafingRight;
                            }
                        }
                        if (!this.strafe(livingentity, 0.0F, this.strafingRight ? 0.5F : -0.5F)) {
                            this.strafingRight = !this.strafingRight;
                        }
                    }
                }

                this.mob.getLookControl().setLookAt(livingentity, 30.0F, 30.0F);

                ItemStack activeStack = this.mob.getUseItem();
                if (this.crossbowState == CrossbowState.UNCHARGED) {
                    if (canSeeEnemy) {
                        this.mob.startUsingItem(ProjectileUtil.getWeaponHoldingHand(this.mob, item -> item instanceof CrossbowItem));
                        this.crossbowState = CrossbowState.CHARGING;
                        this.mob.setChargingCrossbow(true);
                    }
                } else if (this.crossbowState == CrossbowState.CHARGING) {
                    if (!this.mob.isUsingItem()) {
                        this.crossbowState = CrossbowState.UNCHARGED;
                        this.mob.setChargingCrossbow(false);
                    } else {
                        int i = this.mob.getTicksUsingItem();
                        if (i >= CrossbowItem.getChargeDuration(activeStack) || CrossbowItem.isCharged(activeStack)) {
                            this.mob.releaseUsingItem();
                            this.crossbowState = CrossbowState.CHARGED;
                            this.attackDelay = 20 + this.mob.getRandom().nextInt(20);
                            if (this.mob.getOffhandItem().getItem() instanceof FireworkRocketItem) {
                                this.mob.startUsingItem(InteractionHand.OFF_HAND);
                            }
                            this.mob.setChargingCrossbow(false);
                        }
                    }
                } else if (this.crossbowState == CrossbowState.CHARGED) {
                    --this.attackDelay;
                    if (this.attackDelay <= 0) {
                        this.attackDelay = 0;
                        this.crossbowState = CrossbowState.READY_TO_ATTACK;
                    }
                } else if (safeToShoot) {
                    this.mob.performRangedAttack(livingentity, 1.0F);
                    CrossbowItem.setCharged(this.getCrossbow(), false);
                    this.crossbowState = CrossbowState.UNCHARGED;
                }

            }
        }

        private ItemStack getCrossbow() {
            return this.mob.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this.mob, item -> item instanceof CrossbowItem));
        }

        private boolean isAllyToAvoid(Entity entity, LivingEntity target) {
            return entity instanceof Raider
                    && !(entity instanceof Tormentor)
                    && entity != target
                    && entity.isAlive()
                    && !entity.isPassengerOfSameVehicle(this.mob)
                    && (this.mob.isAlliedTo(entity) || this.mob.getTeam() == entity.getTeam());
        }

        private boolean isSafeToShoot(LivingEntity target) {
            Vec3 start = this.mob.getEyePosition();
            Vec3 end = new Vec3(target.getX(), target.getY(0.5D), target.getZ());
            Vec3 shot = end.subtract(start);
            boolean multiShot = EnchantmentHelper.getTagEnchantmentLevel(Enchantments.MULTISHOT, this.getCrossbow()) > 0;
            AABB area = new AABB(start, end).inflate(BLAST_RADIUS);
            for (Raider raider : this.mob.level().getEntitiesOfClass(Raider.class, area, entity -> this.isAllyToAvoid(entity, target))) {
                AABB box = raider.getBoundingBox().inflate(0.6D);
                if (isInPath(box, start, end)) {
                    return false;
                }
                if (multiShot) {
                    float angle = 10.0F * Mth.DEG_TO_RAD;
                    if (isInPath(box, start, start.add(shot.yRot(angle))) || isInPath(box, start, start.add(shot.yRot(-angle)))) {
                        return false;
                    }
                }
                if (raider.distanceToSqr(end) <= Mth.square(BLAST_RADIUS) && this.isExposedToBlast(end, raider)) {
                    return false;
                }
            }
            return true;
        }

        private static boolean isInPath(AABB box, Vec3 start, Vec3 end) {
            return box.contains(start) || box.clip(start, end).isPresent();
        }

        private boolean isExposedToBlast(Vec3 blastPos, Entity entity) {
            for (int i = 0; i < 2; ++i) {
                Vec3 point = new Vec3(entity.getX(), entity.getY(0.5D * (double) i), entity.getZ());
                HitResult hitResult = this.mob.level().clip(new ClipContext(blastPos, point, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.mob));
                if (hitResult.getType() == HitResult.Type.MISS) {
                    return true;
                }
            }
            return false;
        }

        private boolean strafe(LivingEntity target, float forward, float right) {
            if (this.mob.isPassenger()) {
                return true;
            }
            this.mob.lookAt(target, 30.0F, 30.0F);
            float yRot = this.mob.getYRot() * Mth.DEG_TO_RAD;
            double x = Math.signum(right) * Mth.cos(yRot) - Math.signum(forward) * Mth.sin(yRot);
            double z = Math.signum(forward) * Mth.cos(yRot) + Math.signum(right) * Mth.sin(yRot);
            NodeEvaluator nodeEvaluator = this.mob.getNavigation().getNodeEvaluator();
            if (nodeEvaluator.getBlockPathType(this.mob.level(), Mth.floor(this.mob.getX() + x), this.mob.getBlockY(), Mth.floor(this.mob.getZ() + z)) != BlockPathTypes.WALKABLE) {
                return false;
            }
            this.mob.getMoveControl().strafe(forward, right);
            return true;
        }

        private boolean isCrossbowUncharged() {
            return this.crossbowState == CrossbowState.UNCHARGED;
        }

        enum CrossbowState {
            UNCHARGED,
            CHARGING,
            CHARGED,
            READY_TO_ATTACK;
        }
    }
}
