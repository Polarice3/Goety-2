package com.Polarice3.Goety.common.network.server;

import com.Polarice3.Goety.client.events.StructureMusicEvent;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public class SStructureMusicPacket {
    @Nullable
    private final ResourceLocation music;

    public SStructureMusicPacket(@Nullable ResourceLocation music) {
        this.music = music;
    }

    public static void encode(SStructureMusicPacket packet, FriendlyByteBuf buffer) {
        buffer.writeNullable(packet.music, FriendlyByteBuf::writeResourceLocation);
    }

    public static SStructureMusicPacket decode(FriendlyByteBuf buffer) {
        return new SStructureMusicPacket(buffer.readNullable(FriendlyByteBuf::readResourceLocation));
    }

    public static void consume(SStructureMusicPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (ctx.get().getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
                StructureMusicEvent.setStructureMusic(packet.music);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
