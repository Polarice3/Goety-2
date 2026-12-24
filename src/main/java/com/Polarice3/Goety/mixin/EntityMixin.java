package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.effects.GoetyEffects;
import com.Polarice3.Goety.common.entities.hostile.WitherNecromancer;
import com.Polarice3.Goety.common.entities.neutral.AbstractVine;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.config.MobsConfig;
import com.Polarice3.Goety.init.ModSoundTypes;
import com.Polarice3.Goety.utils.*;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @ModifyVariable(at = @At("HEAD"), method = "turn", ordinal = 0, argsOnly = true)
    private double I$XRotate(double value) {
        return this.goety2$playerPerspectiveValue(value);
    }

    @ModifyVariable(at = @At("HEAD"), method = "turn", ordinal = 1, argsOnly = true)
    private double I$YRotate(double value) {
        return this.goety2$playerPerspectiveValue(value);
    }

    @Unique
    private double goety2$playerPerspectiveValue(double value) {
        boolean flag = (Entity) (Object) this instanceof Player player && SEHelper.hasCamera(player);
        return flag ? 0 : value;
    }

    @Inject(
            method = {"isAlliedTo(Lnet/minecraft/world/entity/Entity;)Z"},
            at = @At(value = "HEAD"),
            cancellable = true
    )
    private void goety2$isAlliedTo(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Entity thisEntity = (Entity) (Object) this;
        Player player = null;
        if (entity instanceof Player player1) {
            player = player1;
        } else if (MobUtil.getOwner(entity) instanceof Player player1) {
            player = player1;
        }
        if (player != null) {
            if (thisEntity instanceof LivingEntity livingEntity) {
                if (MainConfig.GoodwillFullAlly.get()) {
                    if (SEHelper.isAlly(player, livingEntity)) {
                        cir.setReturnValue(true);
                    }
                }
            }
        }
        if (thisEntity instanceof Player player1) {
            if (MobsConfig.OwnerAttackCancel.get()) {
                if (entity instanceof IOwned owned) {
                    if (owned.getMasterOwner() == player1) {
                        cir.setReturnValue(true);
                    }
                }
            }
        }
        if (entity instanceof WitherNecromancer) {
            if (thisEntity instanceof WitherSkeleton || thisEntity instanceof Skeleton || thisEntity instanceof Blaze) {
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(
            method = {"canCollideWith(Lnet/minecraft/world/entity/Entity;)Z"},
            at = @At(value = "HEAD"),
            cancellable = true
    )
    protected void canCollideWith(Entity other, CallbackInfoReturnable<Boolean> cir) {
        if(other instanceof AbstractVine vine && vine.passableEntities((Entity)(Object)this)){
            cir.setReturnValue(false);
        }
        if ((Entity) (Object) this instanceof LivingEntity livingEntity && livingEntity.hasEffect(GoetyEffects.TANGLED.get())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = {"push(DDD)V"},
            at = @At(value = "HEAD"),
            cancellable = true)
    public void push(double p_20286_, double p_20287_, double p_20288_, CallbackInfo callbackInfo) {
        if ((Entity) (Object) this instanceof LivingEntity livingEntity && livingEntity.hasEffect(GoetyEffects.TANGLED.get())) {
            callbackInfo.cancel();
        }
    }

    @Inject(method = "isSwimming", at = @At("HEAD"), cancellable = true)
    public void isSwimming(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if ((Entity) (Object) this instanceof LivingEntity livingEntity && livingEntity.hasEffect(GoetyEffects.PLUNGE.get())) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }

    @Inject(method = "playStepSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At(value = "TAIL"))
    protected void playStepSound(BlockPos blockPos, BlockState blockState, CallbackInfo callbackInfo) {
        Entity entity = (Entity) (Object) this;
        SoundType soundtype = blockState.getSoundType(entity.level, blockPos, entity);
        if (soundtype == ModSoundTypes.MOD_METAL){
            entity.playSound(SoundEvents.STONE_STEP, (soundtype.getVolume() * 0.15F) * Mth.randomBetween(entity.level.getRandom(), 0.8F, 1.0F), Mth.randomBetween(entity.level.getRandom(), 0.8F, 1.0F));
            entity.playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, (soundtype.getVolume() * 0.15F) * Mth.randomBetween(entity.level.getRandom(), 0.8F, 1.0F), Mth.randomBetween(entity.level.getRandom(), 0.8F, 1.0F));
        }
    }

    @Inject(method = "makeStuckInBlock(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/phys/Vec3;)V", at = @At(value = "HEAD"), cancellable = true)
    public void makeStuckInBlock(BlockState blockState, Vec3 vec3, CallbackInfo callbackInfo) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof LivingEntity livingEntity){
            if (blockState.getBlock() instanceof WebBlock) {
                if (livingEntity.hasEffect(GoetyEffects.CLIMBING.get())) {
                    callbackInfo.cancel();
                }
            }
            if (blockState.getBlock() instanceof PowderSnowBlock){
                if (CuriosFinder.hasFrostRobes(livingEntity)){
                    callbackInfo.cancel();
                }
            }
        }
    }

    @Inject(method = "fireImmune", at = @At("HEAD"), cancellable = true)
    public void fireImmune(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof LivingEntity livingEntity){
            if (CuriosFinder.hasUnholyHat(livingEntity) || CuriosFinder.hasUnholyRobe(livingEntity)){
                callbackInfoReturnable.setReturnValue(true);
            }
        }
    }

    @Inject(method = "getLightLevelDependentMagicValue", at = @At("HEAD"), cancellable = true)
    public void goetyLightLevelMagicValue(CallbackInfoReturnable<Float> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof LivingEntity livingEntity && MiscCapHelper.isSunscreen(livingEntity)) {
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = "canSpawnSprintParticle", at = @At(value = "HEAD"), cancellable = true)
    public void canSpawnSprintParticle(CallbackInfoReturnable<Boolean> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof Player player) {
            if (LichdomHelper.isLich(player) && LichdomHelper.isInLichMode(player)) {
                if (!LichdomHelper.hasLegs(player)) {
                    cir.setReturnValue(false);
                }
            }
        }
    }

    @Inject(method = "remove", at = @At(value = "HEAD"))
    public void goetyRemove(Entity.RemovalReason reason, CallbackInfo callbackInfo) {
        Entity entity = (Entity) (Object) this;
        if (entity instanceof IOwned && entity instanceof Mob mob) {
            if (reason.shouldDestroy()) {
                ServantUtil.leaveAutoTeam(mob);
            }
        }
    }
}
