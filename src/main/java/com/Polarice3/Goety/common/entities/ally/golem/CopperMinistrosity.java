package com.Polarice3.Goety.common.entities.ally.golem;

import com.Polarice3.Goety.client.particles.ModParticleTypes;
import com.Polarice3.Goety.client.particles.SmashParticleOption;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.ai.ModMeleeAttackGoal;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.init.ModSounds;
import com.Polarice3.Goety.utils.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class CopperMinistrosity extends StoneMinistrosity{
    private static final UUID SPEED_MODIFIER_CHARGED_UUID = UUID.fromString(ModUUIDUtil.uuidString("entity.goety.copper_monstrosity.movement_speed"));
    private static final AttributeModifier SPEED_MODIFIER_CHARGED = new AttributeModifier(SPEED_MODIFIER_CHARGED_UUID, "Charged Speed Bonus", 0.25D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    private static final EntityDataAccessor<Integer> CHARGE_LEVEL = SynchedEntityData.defineId(CopperMinistrosity.class, EntityDataSerializers.INT);
    public int chargeTick;
    public int preChargeTick;

    public CopperMinistrosity(EntityType<? extends Owned> type, Level worldIn) {
        super(type, worldIn);
    }

    public void attackGoal() {
        this.goalSelector.addGoal(4, new ModMeleeAttackGoal(this, 1.0D, true){

            protected int getAttackInterval() {
                if (CopperMinistrosity.this.isCharged()) {
                    return this.adjustedTickDelay(10);
                }
                return this.adjustedTickDelay(20);
            }

            protected double getAttackReachSqr(LivingEntity p_33825_) {
                return 2.0F + p_33825_.getBbWidth();
            }
        });
    }

    public static AttributeSupplier.Builder setCustomAttributes(){
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, AttributesConfig.CopperMinistrosityHealth.get())
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.CopperMinistrosityDamage.get())
                .add(Attributes.ARMOR, AttributesConfig.CopperMinistrosityArmor.get())
                .add(ForgeMod.STEP_HEIGHT_ADDITION.get(), 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75D)
                .add(Attributes.FOLLOW_RANGE, AttributesConfig.CopperMinistrosityFollowRange.get());
    }

    public void setConfigurableAttributes(){
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.MAX_HEALTH), AttributesConfig.CopperMinistrosityHealth.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ARMOR), AttributesConfig.CopperMinistrosityArmor.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.ATTACK_DAMAGE), AttributesConfig.CopperMinistrosityDamage.get());
        MobUtil.setBaseAttributes(this.getAttribute(Attributes.FOLLOW_RANGE), AttributesConfig.CopperMinistrosityFollowRange.get());
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(CHARGE_LEVEL, 0);
    }

    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("ChargeLevel", this.getChargeLevel());
        compound.putInt("ChargeTick", this.chargeTick);
        compound.putInt("PreChargeTick", this.preChargeTick);
    }

    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("ChargeLevel")) {
            this.setChargeLevel(compound.getInt("ChargeLevel"));
        }
        if (compound.contains("ChargeTick")) {
            this.chargeTick = compound.getInt("ChargeTick");
        }
        if (compound.contains("PreChargeTick")) {
            this.preChargeTick = compound.getInt("PreChargeTick");
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.MINISTROSITY_COPPER_IDLE.get();
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource p_21239_) {
        return ModSounds.MINISTROSITY_COPPER_HURT.get();
    }

    @Override
    public SoundEvent getCelebrateSound() {
        return ModSounds.MINISTROSITY_COPPER_IDLE.get();
    }

    public void setChargeLevel(int chargeLevel) {
        this.entityData.set(CHARGE_LEVEL, Math.min(chargeLevel, 3));
    }

    public int getChargeLevel() {
        return this.entityData.get(CHARGE_LEVEL);
    }

    public void increaseChargeLevel() {
        if (this.getChargeLevel() < 3) {
            this.setChargeLevel(this.getChargeLevel() + 1);
            for (int i = 0; i < 5; ++i) {
                this.electricParticles();
            }
        }
    }

    public void setFullCharge() {
        if (this.getChargeLevel() < 3) {
            this.playSound(ModSounds.MINISTROSITY_COPPER_FULL_CHARGE.get());
            for(LivingEntity livingEntity : this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.0D), livingEntity1 -> !MobUtil.areAllies(this, livingEntity1) && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(livingEntity1))) {
                this.pushAway(livingEntity);
            }
            if (this.level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(new SmashParticleOption(ColorUtil.YELLOW, 2, 10), this.getX(), this.getY() + 0.25F, this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0F);
            }
        }
        this.setChargeLevel(3);
        this.chargeTick = 0;
    }

    public boolean isCharged() {
        return this.getChargeLevel() >= 3;
    }

    private void pushAway(Entity p_33340_) {
        double d0 = p_33340_.getX() - this.getX();
        double d1 = p_33340_.getZ() - this.getZ();
        double d2 = Math.max(d0 * d0 + d1 * d1, 0.001D);
        p_33340_.push(d0 / d2 * 2.0D, 0.2D, d1 / d2 * 2.0D);
    }

    public void electricParticles() {
        if (this.level instanceof ServerLevel serverLevel) {
            double d0 = serverLevel.getRandom().nextGaussian() * 0.02D;
            double d1 = serverLevel.getRandom().nextGaussian() * 0.02D;
            double d2 = serverLevel.getRandom().nextGaussian() * 0.02D;
            serverLevel.sendParticles(ModParticleTypes.ELECTRIC.get(), this.getRandomX(0.5D), this.getRandomY(), this.getRandomZ(0.5D), 0, d0, d1, d2, 0.5F);
        }
    }

    protected float getDamageAfterMagicAbsorb(DamageSource p_34149_, float p_34150_) {
        p_34150_ = super.getDamageAfterMagicAbsorb(p_34149_, p_34150_);
        if (p_34149_.getEntity() == this) {
            p_34150_ = 0.0F;
        }

        if (this.isCharged()) {
            p_34150_ *= 1.25F;
        }

        if (ModDamageSource.shockAttacks(p_34149_) || p_34149_.is(DamageTypeTags.IS_LIGHTNING)) {
            p_34150_ *= 0.65F;
        }

        if (p_34149_.is(DamageTypeTags.IS_LIGHTNING)){
            this.setFullCharge();
        }

        return p_34150_;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance instance) {
        if (instance.getEffect() == GoetyEffects.SPASMS.get()) {
            net.minecraftforge.event.entity.living.MobEffectEvent.Applicable event = new net.minecraftforge.event.entity.living.MobEffectEvent.Applicable(this, instance);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
            return event.getResult() == net.minecraftforge.eventbus.api.Event.Result.ALLOW;
        }
        return super.canBeAffected(instance);
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag && this.isCharged() && entityIn instanceof LivingEntity livingEntity) {
            livingEntity.addEffect(new MobEffectInstance(GoetyEffects.SPASMS.get(), MathHelper.secondsToTicks(5)), this);
        }
        return flag;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level.isClientSide) {
            AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (attribute != null) {
                if (this.isCharged()) {
                    attribute.removeModifier(SPEED_MODIFIER_CHARGED);
                    attribute.addTransientModifier(SPEED_MODIFIER_CHARGED);
                } else {
                    attribute.removeModifier(SPEED_MODIFIER_CHARGED);
                }
            }
            if (this.isCharged()) {
                if (this.preChargeTick > 0) {
                    this.preChargeTick = 0;
                }
                if (this.chargeTick % 40 == 0) {
                    this.playSound(ModSounds.MINISTROSITY_COPPER_CHARGE_3.get());
                }
                ++this.chargeTick;
                this.electricParticles();
                if (this.chargeTick >= MathHelper.secondsToTicks(10)) {
                    this.setChargeLevel(0);
                }
            } else {
                if (this.chargeTick > 0) {
                    this.chargeTick = 0;
                }
                if (this.getTarget() != null && this.getTarget().isAlive()) {
                    ++this.preChargeTick;
                    if (this.preChargeTick % 20 == 0) {
                        this.electricParticles();
                    }
                    if (this.preChargeTick == MathHelper.secondsToTicks(16)) {
                        this.increaseChargeLevel();
                        this.playSound(ModSounds.MINISTROSITY_COPPER_CHARGE_1.get());
                    }
                    if (this.preChargeTick == MathHelper.secondsToTicks(18)) {
                        this.increaseChargeLevel();
                        this.playSound(ModSounds.MINISTROSITY_COPPER_CHARGE_2.get());
                    }
                    if (this.preChargeTick == MathHelper.secondsToTicks(20)) {
                        this.setFullCharge();
                    }
                } else {
                    if (this.preChargeTick > 0) {
                        --this.preChargeTick;
                    }
                }
            }
        }
    }

    @Override
    public int getAttackTime() {
        int baseSpeed = super.getAttackTime();
        if (this.isCharged()) {
            return baseSpeed / 2;
        }
        return baseSpeed;
    }

    @Override
    public float getAttackSpeed() {
        float baseSpeed = super.getAttackSpeed();
        if (this.isCharged()) {
            return baseSpeed * 0.5F;
        }
        return baseSpeed;
    }

    public InteractionResult mobInteract(Player pPlayer, InteractionHand p_230254_2_) {
        if (!this.level.isClientSide) {
            ItemStack itemstack = pPlayer.getItemInHand(p_230254_2_);
            if (this.getTrueOwner() != null && pPlayer == this.getTrueOwner()) {
                if (itemstack.is(Tags.Items.INGOTS_COPPER) && this.getHealth() < this.getMaxHealth()) {
                    if (!pPlayer.getAbilities().instabuild) {
                        itemstack.shrink(1);
                    }
                    this.heal(this.getMaxHealth() / 2.0F);
                    this.gameEvent(GameEvent.EAT, this);
                    this.playSound(this.getEatingSound(itemstack), 1.0F, 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.4F);
                    if (this.level instanceof ServerLevel serverLevel) {
                        for (int i = 0; i < 7; ++i) {
                            double d0 = serverLevel.random.nextGaussian() * 0.02D;
                            double d1 = serverLevel.random.nextGaussian() * 0.02D;
                            double d2 = serverLevel.random.nextGaussian() * 0.02D;
                            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getRandomX(1.0D), this.getRandomY(), this.getRandomZ(1.0D), 0, d0, d1, d2, 0.5F);
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }
}
