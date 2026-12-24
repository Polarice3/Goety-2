package com.Polarice3.Goety.common.events;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SStructureMusicPacket;
import com.Polarice3.Goety.common.world.structures.ModStructureMusic;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Goety.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class StructureMusicEvents {
    private static final Map<UUID, ResourceLocation> LAST_SENT = new HashMap<>();
    private static final ResourceLocation NONE = Goety.location("none");

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            if (event.player instanceof ServerPlayer player) {
                if (player.tickCount % 20 == 0) {
                    ResourceLocation found = findMusic(player.level, player.blockPosition());
                    ResourceLocation key = found == null ? NONE : found;
                    if (!Objects.equals(LAST_SENT.get(player.getUUID()), key)) {
                        LAST_SENT.put(player.getUUID(), key);
                        ModNetwork.sendToClient(player, new SStructureMusicPacket(found));
                    }
                }
            }
        }

    }

    @Nullable
    private static ResourceLocation findMusic(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            StructureManager structureManager = serverLevel.structureManager();
            for (ModStructureMusic.StructureMusic music : ModStructureMusic.getAll()) {
                if (structureManager.getStructureWithPieceAt(pos, music.structures()).isValid()) {
                    return music.id();
                }
            }
        }
        return null;
    }

    private static void reset(PlayerEvent event) {
        LAST_SENT.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLogOut(PlayerEvent.PlayerLoggedOutEvent event) {
        reset(event);
    }

    @SubscribeEvent
    public static void onLogIn(PlayerEvent.PlayerLoggedInEvent event) {
        reset(event);
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        reset(event);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        reset(event);
    }
}
