package com.Polarice3.Goety.client.events;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.audio.StructureLoopMusic;
import com.Polarice3.Goety.common.world.structures.ModStructureMusic;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.mixin.MusicManagerAccessor;
import com.Polarice3.Goety.mixin.SoundEngineAccessor;
import com.Polarice3.Goety.mixin.SoundManagerAccessor;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Goety.MOD_ID, value = Dist.CLIENT)
public class StructureMusicEvent {
    public static final int FADE_TICKS = 60;
    public static final int LEAVE_GRACE_TICKS = 60;
    public static final int VANILLA_RESUME_DELAY = 100;
    public static final int START_TIMEOUT = 20;
    @Nullable
    private static ResourceLocation serverMusic;
    @Nullable
    private static ResourceLocation lingeringMusic;
    private static int graceTicks;
    @Nullable
    private static StructureLoopMusic current;
    private static int currentTicks;
    @Nullable
    private static ResourceLocation failedMusic;
    private static float vanillaFade = 1.0F;
    @Nullable
    private static SoundInstance fadedVanilla;
    private static boolean overriding;

    public static void setStructureMusic(@Nullable ResourceLocation id) {
        if (id == null && serverMusic != null) {
            lingeringMusic = serverMusic;
            graceTicks = LEAVE_GRACE_TICKS;
        } else if (id != null) {
            lingeringMusic = null;
            graceTicks = 0;
            failedMusic = null;
        }
        serverMusic = id;
    }

    public static boolean isOverridingVanilla() {
        return overriding;
    }

    @Nullable
    private static ModStructureMusic.StructureMusic getWantedMusic(Minecraft minecraft) {
        if (!MainConfig.StructureMusic.get() || minecraft.level == null || minecraft.player == null) {
            return null;
        }
        if (isMuted(minecraft) || isBossMusicPlaying(minecraft.getSoundManager())) {
            return null;
        }
        ResourceLocation id = serverMusic != null ? serverMusic : (graceTicks > 0 ? lingeringMusic : null);
        ModStructureMusic.StructureMusic music = ModStructureMusic.get(id);
        if (music == null || music.id().equals(failedMusic) || !hasPlayableSound(minecraft.getSoundManager(), music)) {
            return null;
        }
        return music;
    }

    private static boolean isMuted(Minecraft minecraft) {
        return minecraft.options.getSoundSourceVolume(SoundSource.MASTER) <= 0.0F
                || minecraft.options.getSoundSourceVolume(SoundSource.MUSIC) <= 0.0F;
    }

    private static boolean isBossMusicPlaying(SoundManager soundManager) {
        return isActive(soundManager, ClientEvents.BOSS_MUSIC)
                || isActive(soundManager, ClientEvents.PRE_BOSS_MUSIC)
                || isActive(soundManager, ClientEvents.POST_BOSS_MUSIC);
    }

    private static boolean isActive(SoundManager soundManager, @Nullable SoundInstance instance) {
        return instance != null && soundManager.isActive(instance);
    }

    private static boolean hasPlayableSound(SoundManager soundManager, ModStructureMusic.StructureMusic music) {
        WeighedSoundEvents events = soundManager.getSoundEvent(music.sound().get().getLocation());
        return events != null && events.getWeight() > 0;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            if (current != null || overriding) {
                reset();
            }
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        if (graceTicks > 0) {
            graceTicks--;
        }
        SoundManager soundManager = minecraft.getSoundManager();
        MusicManager musicManager = minecraft.getMusicManager();

        if (current != null && isMuted(minecraft)) {
            current.stopNow();
            soundManager.stop(current);
        }
        if (current != null && ++currentTicks > START_TIMEOUT && current.getTicksExisted() <= 0 && !current.isStopped()) {
            failedMusic = current.getMusic().id();
            current.stopNow();
            soundManager.stop(current);
        }
        ModStructureMusic.StructureMusic wanted = getWantedMusic(minecraft);

        if (current != null) {
            boolean ended = current.isStopped()
                    || (currentTicks > START_TIMEOUT && !soundManager.isActive(current));
            if (ended) {
                current = null;
            } else if (current.getMusic() != wanted) {
                current.fadeOut();
            } else if (current.isFadingOut()) {
                current.fadeIn();
            }
        }

        if (wanted != null) {
            overriding = true;
            SoundInstance vanilla = ((MusicManagerAccessor) musicManager).goety$getCurrentMusic();
            if (vanilla != null && soundManager.isActive(vanilla)) {
                fadedVanilla = vanilla;
                vanillaFade = Math.max(0.0F, vanillaFade - 1.0F / FADE_TICKS);
                setChannelVolume(soundManager, vanilla, vanillaFade);
                if (vanillaFade <= 0.0F) {
                    musicManager.stopPlaying();
                    fadedVanilla = null;
                    vanillaFade = 1.0F;
                }
                return;
            }
            fadedVanilla = null;
            vanillaFade = 1.0F;
            if (current == null) {
                current = new StructureLoopMusic(wanted, FADE_TICKS);
                currentTicks = 0;
                soundManager.play(current);
            }
        } else {
            if (fadedVanilla != null) {
                if (soundManager.isActive(fadedVanilla)) {
                    vanillaFade = Math.min(1.0F, vanillaFade + 1.0F / FADE_TICKS);
                    setChannelVolume(soundManager, fadedVanilla, vanillaFade);
                    if (vanillaFade >= 1.0F) {
                        fadedVanilla = null;
                    }
                } else {
                    fadedVanilla = null;
                    vanillaFade = 1.0F;
                }
            }
            if (current == null && fadedVanilla == null && overriding) {
                overriding = false;
                ((MusicManagerAccessor) musicManager).goety$setNextSongDelay(VANILLA_RESUME_DELAY);
            }
        }
    }

    private static void setChannelVolume(SoundManager soundManager, SoundInstance instance, float fade) {
        Map<SoundInstance, ChannelAccess.ChannelHandle> channels = ((SoundEngineAccessor) ((SoundManagerAccessor) soundManager).goety$getSoundEngine()).goety$getInstanceToChannel();
        ChannelAccess.ChannelHandle handle = channels.get(instance);
        if (handle != null) {
            float base = Mth.clamp(instance.getVolume() * Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MUSIC), 0.0F, 1.0F);
            float volume = base * fade;
            handle.execute((Channel channel) -> channel.setVolume(volume));
        }
    }

    public static void reset() {
        Minecraft minecraft = Minecraft.getInstance();
        if (current != null) {
            current.stopNow();
            minecraft.getSoundManager().stop(current);
            current = null;
        }
        currentTicks = 0;
        failedMusic = null;
        serverMusic = null;
        lingeringMusic = null;
        graceTicks = 0;
        fadedVanilla = null;
        vanillaFade = 1.0F;
        overriding = false;
    }

    @SubscribeEvent
    public static void onLogOut(ClientPlayerNetworkEvent.LoggingOut event) {
        reset();
    }
}
