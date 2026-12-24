package com.Polarice3.Goety.mixin;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;

@Mixin(MusicManager.class)
public interface MusicManagerAccessor {

    @Nullable
    @Accessor("currentMusic")
    SoundInstance goety$getCurrentMusic();

    @Accessor("nextSongDelay")
    void goety$setNextSongDelay(int delay);
}
