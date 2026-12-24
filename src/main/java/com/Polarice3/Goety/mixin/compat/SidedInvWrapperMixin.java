package com.Polarice3.Goety.mixin.compat;

import com.Polarice3.Goety.common.blocks.entities.SealerHooks;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SidedInvWrapper.class, remap = false)
public abstract class SidedInvWrapperMixin {
    @Shadow
    @Final
    protected WorldlyContainer inv;

    @Inject(method = "extractItem", at = @At("HEAD"), cancellable = true)
    private void goety$noExtractFromSealed(int slot, int amount, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
        if (SealerHooks.isContainerSealed(this.inv)) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
