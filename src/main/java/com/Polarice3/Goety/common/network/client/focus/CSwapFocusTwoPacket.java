package com.Polarice3.Goety.common.network.client.focus;

import com.Polarice3.Goety.utils.FocusReservation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CSwapFocusTwoPacket {
    public int swapWith;

    public CSwapFocusTwoPacket(int swapWith){
        this.swapWith = swapWith;
    }

    public static void encode(CSwapFocusTwoPacket packet, FriendlyByteBuf buffer) {
        buffer.writeInt(packet.swapWith);
    }

    public static CSwapFocusTwoPacket decode(FriendlyByteBuf buffer) {
        return new CSwapFocusTwoPacket(buffer.readInt());
    }

    public static void consume(CSwapFocusTwoPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> swapFocus(packet.swapWith, ctx.get().getSender()));
    }

    public static void swapFocus(int swapSlot, Player player) {
        if (player != null) {
            FocusReservation.toggle(player, FocusReservation.Source.INVENTORY, swapSlot);
        }
    }
}
