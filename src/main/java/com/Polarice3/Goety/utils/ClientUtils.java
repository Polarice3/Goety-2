package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.client.gui.screen.inventory.ExcavationPlanScreen;
import com.Polarice3.Goety.mixin.ClientModLoaderAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.LoadingFailedException;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ClientUtils {
    public static boolean noLoadingExceptions() {
        System.out.println();
        LoadingFailedException error = ClientModLoaderAccessor.getError();
        return error == null || error.getErrors().isEmpty();
    }

    public static PlayerInfo getPlayerInfo(UUID playerId) {
        if (playerId != null) {
            ClientPacketListener listener = Minecraft.getInstance().getConnection();
            if (listener != null) {
                return listener.getPlayerInfo(playerId);
            }
        }
        return null;
    }

    public static ResourceLocation getSkinTextureLocation(UUID uuid, @Nullable PlayerInfo playerInfo) {
        return playerInfo == null ? DefaultPlayerSkin.getDefaultSkin(uuid) : playerInfo.getSkinLocation();
    }

    public static String getModelName(UUID uuid, @Nullable PlayerInfo playerInfo) {
        return playerInfo == null ? DefaultPlayerSkin.getSkinModelName(uuid) : playerInfo.getModelName();
    }

    @Nullable
    public static ResourceLocation getCloakTextureLocation(@Nullable PlayerInfo playerInfo) {
        return playerInfo == null ? null : playerInfo.getCapeLocation();
    }

    public static boolean isModelPartShown(byte customization, PlayerModelPart part) {
        return (customization & part.getMask()) == part.getMask();
    }

    public static void openExcavationPlan(ItemStack itemStack, InteractionHand hand) {
        ExcavationPlanScreen.open(itemStack, hand);
    }

    public static void openExcavationPlan(ItemStack itemStack, InteractionHand hand, BlockPos clickedPos, Direction clickedDirection) {
        ExcavationPlanScreen.open(itemStack, hand, clickedPos, clickedDirection);
    }
}
