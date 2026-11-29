package com.Polarice3.Goety.common.network.client.focus;

import com.Polarice3.Goety.utils.FocusReservation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CAddFocusToBagPacket {
    public CAddFocusToBagPacket(){
    }

    public static void encode(CAddFocusToBagPacket packet, FriendlyByteBuf buffer) {
    }

    public static CAddFocusToBagPacket decode(FriendlyByteBuf buffer) {
        return new CAddFocusToBagPacket();
    }

    public static void consume(CAddFocusToBagPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = ctx.get().getSender();
            if (player != null) {
                FocusReservation.releaseHeld(player);
            }
        });
    }
}
