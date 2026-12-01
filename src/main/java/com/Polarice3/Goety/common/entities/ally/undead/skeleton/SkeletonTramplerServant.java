package com.Polarice3.Goety.common.entities.ally.undead.skeleton;

import com.Polarice3.Goety.common.entities.ally.illager.raider.AllyTrampler;
import com.Polarice3.Goety.common.entities.hostile.illagers.Trampler;
import com.Polarice3.Goety.common.entities.neutral.Owned;
import com.Polarice3.Goety.config.AttributesConfig;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeMod;

import javax.annotation.Nullable;

public class SkeletonTramplerServant extends AllyTrampler {
    public SkeletonTramplerServant(EntityType<? extends Owned> type, Level worldIn) {
        super(type, worldIn);
    }

    public void miscGoal() {
        this.goalSelector.addGoal(5, new RaiderWanderGoal<>(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
    }

    public static AttributeSupplier.Builder setCustomAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.ARMOR, AttributesConfig.TramplerArmor.get())
                .add(ForgeMod.STEP_HEIGHT_ADDITION.get(), 1.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.ATTACK_DAMAGE, AttributesConfig.TramplerDamage.get());
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    public SoundEvent getAmbientSound() {
        return ModSounds.SKELETON_TRAMPLER_AMBIENT.get();
    }

    public SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return ModSounds.SKELETON_TRAMPLER_HURT.get();
    }

    public SoundEvent getDeathSound() {
        return ModSounds.SKELETON_TRAMPLER_DEATH.get();
    }

    protected SoundEvent getSwimSound() {
        if (this.onGround()) {
            if (!this.isVehicle()) {
                return SoundEvents.SKELETON_HORSE_STEP_WATER;
            }

            ++this.gallopSoundCounter;
            if (this.gallopSoundCounter > 5 && this.gallopSoundCounter % 3 == 0) {
                return SoundEvents.SKELETON_HORSE_GALLOP_WATER;
            }

            if (this.gallopSoundCounter <= 5) {
                return SoundEvents.SKELETON_HORSE_STEP_WATER;
            }
        }

        return SoundEvents.SKELETON_HORSE_SWIM;
    }

    protected void playSwimSound(float p_30911_) {
        if (this.onGround()) {
            super.playSwimSound(0.3F);
        } else {
            super.playSwimSound(Math.min(0.1F, p_30911_ * 25.0F));
        }

    }

    protected boolean isSunSensitive() {
        return this.getArmor().isEmpty();
    }

    @Override
    @Nullable
    public EntityType<? extends Mob> getNecroConvert() {
        return null;
    }

    @Override
    public void convertNewEquipment(Entity entity){
        if (!this.level.isClientSide) {
            if (entity instanceof Trampler trampler) {
                this.equipSaddle(false);
                this.setHealth(trampler.getHealth());
                this.updateArmor();
            } else if (entity instanceof AllyTrampler allyTrampler) {
                if (allyTrampler.hasSaddle()) {
                    this.equipSaddle(false);
                }
                this.setHealth(allyTrampler.getHealth());
                this.updateArmor();
            }
        }
    }
}
