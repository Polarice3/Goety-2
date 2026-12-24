package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.common.blocks.entities.SealerHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HopperBlockEntity.class)
public class HopperBlockEntityMixin {
    @Inject(method = "suckInItems(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/entity/Hopper;)Z", at = @At("HEAD"), cancellable = true)
    private static void goety$noSuckFromSealed(Level level, Hopper hopper, CallbackInfoReturnable<Boolean> cir) {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockPos above = BlockPos.containing(hopper.getLevelX(), hopper.getLevelY() + 1.0D, hopper.getLevelZ());
        if (SealerHooks.isContainerSealed(level, above)) {
            cir.setReturnValue(false);
        }
    }
}
