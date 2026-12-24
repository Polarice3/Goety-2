package com.Polarice3.Goety.common.items.magic;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.api.items.IShowOutlines;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.server.SPlayPlayerSoundPacket;
import com.Polarice3.Goety.utils.ClientUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ExcavationPlan extends Item implements IShowOutlines {
    private static final String EXCAVATE_MODE = "ExcavateMode";
    private static final String DIRECTION = "Direction";
    private static final String POS = "Pos";
    private static final String DIMENSION = "Dimension";
    public static final String QUARRY = "Quarry";
    public static final String TUNNEL = "Tunnel";
    private static final String DEPTH = "Depth";
    private static final String AREA = "Area";
    public static final int[] AREA_OPTIONS = new int[]{3, 5, 7, 9, 11, 13};
    public static final int TUNNEL_MAX_AREA = 7;
    public static final int DEFAULT_DEPTH = 64;
    public static final int MAX_DEPTH = 512;

    public ExcavationPlan() {
        super(new Properties().rarity(Rarity.UNCOMMON));
    }

    public static boolean hasBlock(ItemStack p_40737_) {
        CompoundTag compoundtag = p_40737_.getTag();
        return compoundtag != null && (compoundtag.contains(DIMENSION) || compoundtag.contains(POS));
    }

    private static Optional<ResourceKey<Level>> getBlockDimension(CompoundTag p_40728_) {
        return Level.RESOURCE_KEY_CODEC.parse(NbtOps.INSTANCE, p_40728_.get(DIMENSION)).result();
    }

    @Nullable
    public static GlobalPos getPosition(ItemStack itemStack) {
        if (itemStack.isEmpty()
                || itemStack.getTag() == null
                || !itemStack.getTag().contains(POS)
                || !itemStack.getTag().contains(DIMENSION)) {
            return null;
        }
        CompoundTag tag = itemStack.getOrCreateTag();
        return getPosition(tag);
    }

    @Nullable
    public static GlobalPos getPosition(CompoundTag p_220022_) {
        boolean flag = p_220022_.contains(POS);
        boolean flag1 = p_220022_.contains(DIMENSION);
        if (flag && flag1) {
            Optional<ResourceKey<Level>> optional = getBlockDimension(p_220022_);
            if (optional.isPresent()) {
                BlockPos blockpos = NbtUtils.readBlockPos(p_220022_.getCompound(POS));
                return GlobalPos.of(optional.get(), blockpos);
            }
        }

        return null;
    }

    @Nullable
    public static BlockPos getBlockPos(ItemStack itemStack){
        GlobalPos globalPos = getPosition(itemStack);
        if (globalPos != null){
            return globalPos.pos();
        } else {
            return null;
        }
    }

    public static void setExcavateMode(ItemStack stack, String mode) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(EXCAVATE_MODE, mode);
        stack.setTag(tag);
    }

    public static void setTunnelMode(ItemStack stack, BlockPos blockPos, ResourceKey<Level> resourceKey, Direction direction, int area, int depth) {
        setExcavateMode(stack, TUNNEL);
        CompoundTag tag = stack.getOrCreateTag();
        tag.put(POS, NbtUtils.writeBlockPos(blockPos));
        Level.RESOURCE_KEY_CODEC.encodeStart(NbtOps.INSTANCE, resourceKey).resultOrPartial(Goety.LOGGER::error).ifPresent((p_40731_) -> {
            tag.put(DIMENSION, p_40731_);
        });
        tag.putInt(DIRECTION, direction.ordinal());
        tag.putInt(AREA, area);
        tag.putInt(DEPTH, depth);
        stack.setTag(tag);
    }

    public static void setQuarryMode(ItemStack stack, BlockPos blockPos, ResourceKey<Level> resourceKey, int area, int depth) {
        setExcavateMode(stack, QUARRY);
        CompoundTag tag = stack.getOrCreateTag();
        tag.remove(DIRECTION);
        tag.put(POS, NbtUtils.writeBlockPos(blockPos));
        Level.RESOURCE_KEY_CODEC.encodeStart(NbtOps.INSTANCE, resourceKey).resultOrPartial(Goety.LOGGER::error).ifPresent((p_40731_) -> {
            tag.put(DIMENSION, p_40731_);
        });
        tag.putInt(AREA, area);
        tag.putInt(DEPTH, depth);
        stack.setTag(tag);
    }

    public static String getExcavateMode(CompoundTag tag) {
        boolean flag = tag.contains(EXCAVATE_MODE);
        if (flag){
            return tag.getString(EXCAVATE_MODE);
        }
        return QUARRY;
    }

    public static ExcavationMode getMode(CompoundTag tag) {
        return Objects.equals(getExcavateMode(tag), TUNNEL) ? ExcavationMode.TUNNEL : ExcavationMode.QUARRY;
    }

    public static int sanitizeArea(int area) {
        int best = AREA_OPTIONS[0];
        for (int option : AREA_OPTIONS) {
            if (Math.abs(option - area) < Math.abs(best - area)) {
                best = option;
            }
        }
        return best;
    }

    public static boolean isAreaAllowed(int area, ExcavationMode mode) {
        return mode != ExcavationMode.TUNNEL || area <= TUNNEL_MAX_AREA;
    }

    public static int sanitizeArea(int area, ExcavationMode mode) {
        int best = -1;
        for (int option : AREA_OPTIONS) {
            if (isAreaAllowed(option, mode) && (best < 0 || Math.abs(option - area) < Math.abs(best - area))) {
                best = option;
            }
        }
        return best;
    }

    public static int getAreaRadius(CompoundTag tag) {
        boolean flag = tag.contains(AREA);
        if (flag){
            return tag.getInt(AREA);
        }
        return 0;
    }

    public static int getDepth(CompoundTag tag) {
        boolean flag = tag.contains(DEPTH);
        if (flag){
            return tag.getInt(DEPTH);
        }
        return 0;
    }

    @Nullable
    public static Direction getDirection(CompoundTag tag){
        boolean flag = tag.contains(DIRECTION);
        if (flag){
            return Direction.values()[tag.getInt(DIRECTION)];
        }
        return null;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && !player.isShiftKeyDown() && !player.isCrouching()) {
            Level level = context.getLevel();
            if (level.isClientSide) {
                Direction face = context.getClickedFace();
                Direction direction = face.getAxis().isHorizontal() ? face.getOpposite() : null;
                ClientUtils.openExcavationPlan(context.getItemInHand(), context.getHand(), context.getClickedPos(), direction);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || player.isCrouching()) {
            if (itemstack.getTag() != null && hasBlock(itemstack)) {
                if (!level.isClientSide) {
                    itemstack.setTag(null);
                    player.displayClientMessage(Component.translatable("info.goety.excavate.clear"), true);
                    ModNetwork.sendTo(player, new SPlayPlayerSoundPacket(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F));
                }
                return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
            }
            return InteractionResultHolder.pass(itemstack);
        }
        if (level.isClientSide) {
            ClientUtils.openExcavationPlan(itemstack, hand);
        }
        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, worldIn, tooltip, flagIn);
        addExcavationText(stack, tooltip);
    }

    public static void addExcavationText(ItemStack stack, List<Component> tooltip){
        if (stack.getTag() != null) {
            String mode = Objects.equals(getExcavateMode(stack.getTag()), TUNNEL) ? "info.goety.excavate.mode.tunnel" : "info.goety.excavate.mode.quarry";
            tooltip.add(Component.translatable("info.goety.excavate.mode", Component.translatable(mode)));
            GlobalPos globalPos = getPosition(stack.getTag());
            if (globalPos != null) {
                tooltip.add(Component.translatable("info.goety.focus.Pos2").append(" ").append(Component.translatable("info.goety.focus.PosNum", globalPos.pos().getX(), globalPos.pos().getY(), globalPos.pos().getZ())));
                tooltip.add(Component.translatable("info.goety.focus.PosDim", globalPos.dimension().location().toString()));
            }
            Direction direction = getDirection(stack.getTag());
            if (direction != null){
                tooltip.add(Component.translatable("info.goety.focus.PosDirection", direction.getName()));
            }
            int area = sanitizeArea(getAreaRadius(stack.getTag()), getMode(stack.getTag()));
            tooltip.add(Component.translatable("info.goety.excavate.area", area, area));
            tooltip.add(Component.translatable("info.goety.excavate.depth", getDepth(stack.getTag())));
        }
    }

    public enum ExcavationMode implements StringRepresentable {
        QUARRY("quarry"),
        TUNNEL("tunnel");

        private final String name;
        private final Component displayName;

        private ExcavationMode(String p_61809_) {
            this.name = p_61809_;
            this.displayName = Component.translatable("info.goety.excavate." + p_61809_);
        }

        public String getSerializedName() {
            return this.name;
        }

        public Component getDisplayName() {
            return this.displayName;
        }
    }
}
