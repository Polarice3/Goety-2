package com.Polarice3.Goety.mixin.compat;

import com.Polarice3.Goety.common.blocks.entities.SealerHooks;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = InvWrapper.class, remap = false)
public abstract class InvWrapperMixin {

    @Inject(method = "extractItem", at = @At("HEAD"), cancellable = true)
    private void goety$noExtractFromSealed(int slot, int amount, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
        if (SealerHooks.isContainerSealed(((InvWrapper) (Object) this).getInv())) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }
}
