package com.Polarice3.Goety.common.entities.hostile;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.entities.neutral.AbstractNecromancer;
import com.Polarice3.Goety.common.entities.neutral.AbstractWitherNecromancer;
import com.Polarice3.Goety.common.network.ModServerBossInfo;
import com.Polarice3.Goety.compat.iron.IronLoaded;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.MathHelper;
import com.Polarice3.Goety.utils.MiscCapHelper;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModLootTables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class WitherNecromancer extends AbstractWitherNecromancer implements Enemy {
    private final ModServerBossInfo bossInfo;
    private int callAllyCooldown = 100;

    public WitherNecromancer(EntityType<? extends AbstractNecromancer> type, Level level) {
        super(type, level);
        this.bossInfo = new ModServerBossInfo(this, BossEvent.BossBarColor.PURPLE, false, false);
        this.setHostile(true);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractPiglin.class, true));
    }

    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
    }

    public void readAdditionalSaveData(CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        if (this.hasCustomName()) {
            this.bossInfo.setName(this.getDisplayName());
        }
    }

    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        this.bossInfo.setName(this.getDisplayName());
    }

    public void startSeenByPlayer(ServerPlayer pPlayer) {
        super.startSeenByPlayer(pPlayer);
        if (MainConfig.SpecialBossBar.get()) {
            this.bossInfo.addPlayer(pPlayer);
        }
    }

    public void stopSeenByPlayer(ServerPlayer pPlayer) {
        super.stopSeenByPlayer(pPlayer);
        this.bossInfo.removePlayer(pPlayer);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount % 5 == 0) {
            this.bossInfo.update();
        }
        this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
        MiscCapHelper.updateMobTarget(this);
        if (this.level instanceof ServerLevel serverLevel) {
            int cooldown = MathHelper.secondsToTicks(30);
            if (this.level.getDifficulty() == Difficulty.NORMAL) {
                cooldown = MathHelper.secondsToTicks(10);
            } else if (this.level.getDifficulty() == Difficulty.HARD) {
                cooldown = MathHelper.secondsToTicks(5);
            }
            if (this.callAllyCooldown > 0) {
                --this.callAllyCooldown;
            } else {
                this.callAllyCooldown = this.tryCallAlly(serverLevel) ? cooldown : 40;
            }
        }
    }

    private boolean tryCallAlly(ServerLevel serverLevel) {
        LivingEntity target = this.getTarget();
        if (target == null
                || !target.isAlive()
                || target instanceof WitherSkeleton
                || target instanceof AbstractWitherNecromancer
                || !EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target)
                || !this.hasLineOfSight(target)) {
            return false;
        }

        boolean blazesUseful = !target.fireImmune()
                && !target.hasEffect(MobEffects.FIRE_RESISTANCE)
                && !(target instanceof Player && IronLoaded.IRON_SPELLBOOKS.hasFirewardRing(target));

        double xz = 48.0D;
        AABB searchBox = this.getBoundingBox().inflate(xz, 16.0D, xz);
        Mob ally = null;
        double closest = Double.MAX_VALUE;
        for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class, searchBox, this::isCallableType)) {
            if (!(mob instanceof Blaze) || blazesUseful) {
                double distance = mob.distanceToSqr(this);
                if (distance < closest
                        && !MobUtil.areAllies(mob, target)
                        && mob.canAttack(target)) {
                    closest = distance;
                    ally = mob;
                }
            }
        }
        if (ally == null) {
            return false;
        }

        ally.setTarget(target);
        if (closest > 64.0D || !this.hasLineOfSight(ally)) {
            BlockPos blockPos = this.findCallPosition(serverLevel, ally);
            if (blockPos != null) {
                ally.teleportTo(blockPos.getX() + 0.5D, blockPos.getY(), blockPos.getZ() + 0.5D);
                ally.getNavigation().stop();
                ally.resetFallDistance();
                this.callParticles(serverLevel, ally);
            }
        }
        return true;
    }

    private boolean isCallableType(Mob mob) {
        return (mob instanceof WitherSkeleton || mob instanceof Skeleton || mob instanceof Blaze)
                && mob.isAlive()
                && mob.getTarget() == null
                && !mob.isNoAi()
                && !mob.isPassenger();
    }

    @Nullable
    private BlockPos findCallPosition(ServerLevel serverLevel, Mob mob) {
        EntityDimensions dimensions = mob.getDimensions(mob.getPose());
        BlockPos origin = this.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int range = 4;
        for (int i = 0; i < 8; ++i) {
            int x = origin.getX() + this.random.nextIntBetweenInclusive(-range, range);
            int z = origin.getZ() + this.random.nextIntBetweenInclusive(-range, range);
            pos.set(x, origin.getY() + 1, z);
            if (serverLevel.isLoaded(pos)) {
                int floorLimit = Math.max(serverLevel.getMinBuildHeight(), origin.getY() - 4);
                while (pos.getY() > floorLimit && serverLevel.getBlockState(pos.below()).getCollisionShape(serverLevel, pos.below()).isEmpty()) {
                    pos.move(Direction.DOWN);
                }
                AABB box = dimensions.makeBoundingBox(Vec3.atBottomCenterOf(pos));
                if (serverLevel.noCollision(mob, box) && !serverLevel.containsAnyLiquid(box)) {
                    return pos.immutable();
                }
            }
        }
        return null;
    }

    private void callParticles(ServerLevel serverLevel, Mob mob) {
        float f = 1.5F;
        float f5 = (float) Math.PI * f * f;
        for (int j1 = 0; j1 < 4; ++j1) {
            for (int k1 = 0; (float) k1 < f5; ++k1) {
                float f6 = this.random.nextFloat() * ((float) Math.PI * 2F);
                float f7 = Mth.sqrt(this.random.nextFloat()) * f;
                float f8 = Mth.cos(f6) * f7;
                float f9 = Mth.sin(f6) * f7;
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, mob.getX() + (double) f8, mob.getY(), mob.getZ() + (double) f9, 0, 0, 0.5D, 0, 0.5F);
            }
        }
    }

    @Override
    public void die(DamageSource pCause) {
        super.die(pCause);
        if (!this.level.isClientSide){
            if (this.level instanceof ServerLevel serverLevel){
                for (int k = 0; k < 64; ++k) {
                    float f2 = random.nextFloat() * 4.0F;
                    float f1 = random.nextFloat() * ((float) Math.PI * 2F);
                    double d1 = Mth.cos(f1) * f2;
                    double d2 = 0.01D + random.nextDouble() * 0.5D;
                    double d3 = Mth.sin(f1) * f2;
                    serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX() + d1 * 0.1D, this.getY() + 0.3D, this.getZ() + d3 * 0.1D, 0, d1, d2, d3, 0.5F);
                    serverLevel.sendParticles(ParticleTypes.FLAME, this.getX() + d1 * 0.1D, this.getY() + 0.3D, this.getZ() + d3 * 0.1D, 0, d1, d2, d3, 0.5F);
                }
            }
            if (this.level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                ModLootTables.createLootChest(this,
                        ModBlocks.LOFTY_CHEST.get().defaultBlockState(),
                        this.blockPosition(),
                        pCause);
            }
        }
    }

    @Override
    public boolean isAlliedTo(Entity pEntity) {
        if (super.isAlliedTo(pEntity)) {
            return true;
        } else if (pEntity instanceof WitherSkeleton || pEntity instanceof Skeleton || pEntity instanceof Blaze) {
            return this.getTeam() == null && pEntity.getTeam() == null;
        } else {
            return false;
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }
}
