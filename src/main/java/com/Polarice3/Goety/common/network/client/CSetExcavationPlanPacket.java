package com.Polarice3.Goety.common.network.client;

import com.Polarice3.Goety.common.items.magic.ExcavationPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class CSetExcavationPlanPacket {
    private final InteractionHand hand;
    private final ExcavationPlan.ExcavationMode mode;
    private final BlockPos pos;
    private final int area;
    private final int depth;
    private final Direction direction;

    public CSetExcavationPlanPacket(InteractionHand hand, ExcavationPlan.ExcavationMode mode, BlockPos pos, int area, int depth, Direction direction) {
        this.hand = hand;
        this.mode = mode;
        this.pos = pos;
        this.area = area;
        this.depth = depth;
        this.direction = direction;
    }

    public static void encode(CSetExcavationPlanPacket packet, FriendlyByteBuf buffer) {
        buffer.writeEnum(packet.hand);
        buffer.writeEnum(packet.mode);
        buffer.writeBlockPos(packet.pos);
        buffer.writeVarInt(packet.area);
        buffer.writeVarInt(packet.depth);
        buffer.writeEnum(packet.direction);
    }

    public static CSetExcavationPlanPacket decode(FriendlyByteBuf buffer) {
        return new CSetExcavationPlanPacket(
                buffer.readEnum(InteractionHand.class),
                buffer.readEnum(ExcavationPlan.ExcavationMode.class),
                buffer.readBlockPos(),
                buffer.readVarInt(),
                buffer.readVarInt(),
                buffer.readEnum(Direction.class));
    }

    public static void consume(CSetExcavationPlanPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                ItemStack stack = player.getItemInHand(packet.hand);
                if (stack.getItem() instanceof ExcavationPlan) {
                    int area = ExcavationPlan.sanitizeArea(packet.area, packet.mode);
                    int depth = Math.max(1, Math.min(ExcavationPlan.MAX_DEPTH, packet.depth));
                    if (packet.mode == ExcavationPlan.ExcavationMode.TUNNEL) {
                        Direction direction = packet.direction.getAxis().isHorizontal() ? packet.direction : player.getDirection();
                        ExcavationPlan.setTunnelMode(stack, packet.pos, player.level().dimension(), direction, area, depth);
                    } else {
                        ExcavationPlan.setQuarryMode(stack, packet.pos, player.level().dimension(), area, depth);
                    }
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
