package com.Polarice3.Goety.client.audio;

import com.Polarice3.Goety.common.world.structures.ModStructureMusic;
import com.Polarice3.Goety.utils.ControlledAnimation;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

public class StructureLoopMusic extends AbstractTickableSoundInstance {
    private final ModStructureMusic.StructureMusic music;
    private final ControlledAnimation volumeControl;
    private boolean fadingOut;
    private int ticksExisted;

    public StructureLoopMusic(ModStructureMusic.StructureMusic music, int fadeTicks) {
        super(music.sound().get(), SoundSource.MUSIC, SoundInstance.createUnseededRandom());
        this.music = music;
        this.looping = music.loop();
        this.delay = 0;
        this.relative = true;
        this.attenuation = Attenuation.NONE;
        this.x = 0.0D;
        this.y = 0.0D;
        this.z = 0.0D;
        this.volumeControl = new ControlledAnimation(Math.max(1, fadeTicks));
        this.volume = 0.0F;
    }

    public ModStructureMusic.StructureMusic getMusic() {
        return this.music;
    }

    public void fadeOut() {
        this.fadingOut = true;
    }

    public void fadeIn() {
        this.fadingOut = false;
    }

    public boolean isFadingOut() {
        return this.fadingOut;
    }

    public int getTicksExisted() {
        return this.ticksExisted;
    }

    public void stopNow() {
        this.stop();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (this.isStopped()) {
            return;
        }
        if (this.fadingOut) {
            this.volumeControl.decreaseTimer();
            if (this.volumeControl.getTimer() <= 0) {
                this.stop();
                return;
            }
        } else {
            this.volumeControl.increaseTimer();
        }
        this.volume = this.volumeControl.getAnimationFraction() * this.music.volume();
        this.ticksExisted++;
    }
}
