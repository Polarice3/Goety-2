package com.Polarice3.Goety.common.network.client.focus;

import com.Polarice3.Goety.utils.FocusReservation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CAddFocusToInventoryPacket {
    public CAddFocusToInventoryPacket(){
    }

    public static void encode(CAddFocusToInventoryPacket packet, FriendlyByteBuf buffer) {
    }

    public static CAddFocusToInventoryPacket decode(FriendlyByteBuf buffer) {
        return new CAddFocusToInventoryPacket();
    }

    public static void consume(CAddFocusToInventoryPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = ctx.get().getSender();
            if (player != null) {
                FocusReservation.releaseHeld(player);
            }
        });
    }
}
