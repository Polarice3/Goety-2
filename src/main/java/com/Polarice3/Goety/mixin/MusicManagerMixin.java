package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.client.events.StructureMusicEvent;
import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MusicManager.class)
public class MusicManagerMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void goety$pauseForStructureMusic(CallbackInfo ci) {
        if (StructureMusicEvent.isOverridingVanilla()) {
            ci.cancel();
        }
    }
}
