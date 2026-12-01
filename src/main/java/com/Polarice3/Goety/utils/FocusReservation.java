package com.Polarice3.Goety.utils;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.init.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.*;

public class FocusReservation {
    public static final String WAND_ID = "WandId";
    public static final String RESERVED_BY = "ReservedBy";
    public static final String DISPLAY_FOCUS = "FocusDisplay";
    public static final String BIND_TOKEN = "BindToken";
    public static boolean renderUndimmed = false;

    public enum Source {
        INVENTORY,
        BAG
    }

    public record FocusSlot(Source source, int slot, ItemStack stack) {
    }

    @Nullable
    public static UUID getWandId(ItemStack wand) {
        CompoundTag tag = wand.getTag();
        if (tag != null && tag.hasUUID(WAND_ID)) {
            return tag.getUUID(WAND_ID);
        }
        return null;
    }

    public static UUID getOrCreateWandId(ItemStack wand) {
        UUID uuid = getWandId(wand);
        if (uuid == null) {
            uuid = UUID.randomUUID();
            wand.getOrCreateTag().putUUID(WAND_ID, uuid);
        }
        return uuid;
    }

    @Nullable
    public static UUID getBindToken(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.hasUUID(BIND_TOKEN)) {
            return tag.getUUID(BIND_TOKEN);
        }
        return null;
    }

    private static UUID renewBindToken(ItemStack wand) {
        UUID token = UUID.randomUUID();
        wand.getOrCreateTag().putUUID(BIND_TOKEN, token);
        return token;
    }

    private static boolean isCurrentBinding(ItemStack focus, UUID wandId, @Nullable UUID wandToken) {
        return wandId.equals(getReservedBy(focus)) && Objects.equals(wandToken, getBindToken(focus));
    }

    @Nullable
    public static UUID getReservedBy(ItemStack focus) {
        CompoundTag tag = focus.getTag();
        if (tag != null && tag.hasUUID(RESERVED_BY)) {
            return tag.getUUID(RESERVED_BY);
        }
        return null;
    }

    public static boolean isReserved(ItemStack focus) {
        return !focus.isEmpty() && focus.getItem() instanceof IFocus && getReservedBy(focus) != null;
    }

    public static boolean isReservedBy(ItemStack focus, ItemStack wand) {
        if (focus.isEmpty() || wand.isEmpty()) {
            return false;
        }
        UUID wandId = getWandId(wand);
        return wandId != null && isCurrentBinding(focus, wandId, getBindToken(wand));
    }

    private static void setReservedBy(ItemStack focus, @Nullable UUID wandId) {
        setReservedBy(focus, wandId, null);
    }

    private static void setReservedBy(ItemStack focus, @Nullable UUID wandId, @Nullable UUID token) {
        if (wandId == null) {
            CompoundTag tag = focus.getTag();
            if (tag != null) {
                tag.remove(RESERVED_BY);
                tag.remove(BIND_TOKEN);
                if (tag.isEmpty()) {
                    focus.setTag(null);
                }
            }
        } else {
            CompoundTag tag = focus.getOrCreateTag();
            tag.putUUID(RESERVED_BY, wandId);
            if (token != null) {
                tag.putUUID(BIND_TOKEN, token);
            } else {
                tag.remove(BIND_TOKEN);
            }
        }
    }

    public static List<FocusSlot> collectFocuses(Player player) {
        List<FocusSlot> list = new ArrayList<>();
        ItemStack bag = TotemFinder.findBag(player);
        if (!bag.isEmpty()) {
            FocusBagItemHandler bagHandler = FocusBagItemHandler.get(bag);
            for (int i = 1; i < bagHandler.getSlots(); ++i) {
                ItemStack stack = bagHandler.getStackInSlot(i);
                if (!stack.isEmpty() && stack.getItem() instanceof IFocus) {
                    list.add(new FocusSlot(Source.BAG, i, stack));
                }
            }
        }
        for (int i = 0; i < player.getInventory().items.size(); ++i) {
            ItemStack stack = player.getInventory().items.get(i);
            if (!stack.isEmpty() && stack.getItem() instanceof IFocus) {
                list.add(new FocusSlot(Source.INVENTORY, i, stack));
            }
        }
        return list;
    }

    public static Set<UUID> carriedWandIds(Player player) {
        Set<UUID> set = new HashSet<>();
        for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
            addWandId(set, player.getInventory().getItem(i));
        }
        addWandId(set, player.containerMenu.getCarried());
        return set;
    }

    public static Map<UUID, UUID> carriedWandTokens(Player player) {
        Map<UUID, UUID> map = new HashMap<>();
        for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
            addWandToken(map, player.getInventory().getItem(i));
        }
        addWandToken(map, player.containerMenu.getCarried());
        return map;
    }

    private static void addWandToken(Map<UUID, UUID> map, ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof IWand) {
            UUID uuid = getWandId(stack);
            if (uuid != null) {
                map.put(uuid, getBindToken(stack));
            }
        }
    }

    private static void addWandId(Set<UUID> set, ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof IWand) {
            UUID uuid = getWandId(stack);
            if (uuid != null) {
                set.add(uuid);
            }
        }
    }

    @Nullable
    public static FocusSlot findReservedSlot(Player player, ItemStack wand) {
        UUID wandId = getWandId(wand);
        if (wandId == null) {
            return null;
        }
        UUID wandToken = getBindToken(wand);
        boolean server = !player.level.isClientSide;
        FocusSlot found = null;
        for (FocusSlot focusSlot : collectFocuses(player)) {
            ItemStack focus = focusSlot.stack();
            if (!wandId.equals(getReservedBy(focus))) {
                continue;
            }
            if (found == null && isCurrentBinding(focus, wandId, wandToken)) {
                found = focusSlot;
                if (!server) {
                    break;
                }
            } else if (server) {
                setReservedBy(focus, null);
                markChanged(player, focusSlot);
            }
        }
        return found;
    }

    public static ItemStack findReservedFocus(Player player, ItemStack wand) {
        FocusSlot focusSlot = findReservedSlot(player, wand);
        return focusSlot != null ? focusSlot.stack() : ItemStack.EMPTY;
    }

    public static boolean isLockedForWand(Player player, ItemStack focus, ItemStack wand) {
        UUID owner = getReservedBy(focus);
        if (owner == null) {
            return false;
        }
        UUID wandId = getWandId(wand);
        if (owner.equals(wandId)) {
            return false;
        }
        //Only locked while the owning Wand is carried and this is still that Wand's current binding.
        Map<UUID, UUID> carried = carriedWandTokens(player);
        return carried.containsKey(owner) && Objects.equals(carried.get(owner), getBindToken(focus));
    }

    @Nullable
    private static ItemStack getStackAt(Player player, Source source, int slot) {
        if (source == Source.BAG) {
            ItemStack bag = TotemFinder.findBag(player);
            if (bag.isEmpty()) {
                return null;
            }
            FocusBagItemHandler bagHandler = FocusBagItemHandler.get(bag);
            if (slot < 1 || slot >= bagHandler.getSlots()) {
                return null;
            }
            return bagHandler.getStackInSlot(slot);
        } else {
            if (slot < 0 || slot >= player.getInventory().items.size()) {
                return null;
            }
            return player.getInventory().items.get(slot);
        }
    }

    private static void markChanged(Player player, FocusSlot focusSlot) {
        if (focusSlot.source() == Source.BAG) {
            ItemStack bag = TotemFinder.findBag(player);
            if (!bag.isEmpty()) {
                FocusBagItemHandler.get(bag).setStackInSlot(focusSlot.slot(), focusSlot.stack());
            }
        } else {
            player.getInventory().setChanged();
        }
    }

    public static void toggle(Player player, Source source, int slot) {
        if (player.level.isClientSide) {
            return;
        }
        ItemStack wand = WandUtil.findWand(player);
        if (wand.isEmpty()) {
            return;
        }
        migrateLegacyFocus(player, wand);
        ItemStack focus = getStackAt(player, source, slot);
        if (focus == null || focus.isEmpty() || !(focus.getItem() instanceof IFocus)) {
            return;
        }
        FocusSlot target = new FocusSlot(source, slot, focus);
        if (isReservedBy(focus, wand)) {
            setReservedBy(focus, null);
            markChanged(player, target);
            playSound(player);
            return;
        }
        if (isLockedForWand(player, focus, wand)) {
            player.displayClientMessage(Component.translatable("info.goety.focus.reserved_other"), true);
            return;
        }
        release(player, wand);
        UUID wandId = getOrCreateWandId(wand);
        setReservedBy(focus, wandId, renewBindToken(wand));
        markChanged(player, target);
        playSound(player);
    }

    public static void release(Player player, ItemStack wand) {
        UUID wandId = getWandId(wand);
        if (wandId == null) {
            return;
        }
        for (FocusSlot focusSlot : collectFocuses(player)) {
            if (wandId.equals(getReservedBy(focusSlot.stack()))) {
                setReservedBy(focusSlot.stack(), null);
                markChanged(player, focusSlot);
            }
        }
    }

    public static void onTossed(Player player, ItemStack stack) {
        if (!player.level.isClientSide && !stack.isEmpty()) {
            if (stack.getItem() instanceof IWand) {
                UUID wandId = getWandId(stack);
                if (wandId == null || carriedWandIds(player).contains(wandId)) {
                    return;
                }
                release(player, stack);
                renewBindToken(stack);
                updateDisplayFocus(stack, ItemStack.EMPTY);
            } else if (stack.getItem() instanceof IFocus && getReservedBy(stack) != null) {
                setReservedBy(stack, null);
            }
        }
    }

    public static void releaseHeld(Player player) {
        ItemStack wand = WandUtil.findWand(player);
        if (!wand.isEmpty()) {
            migrateLegacyFocus(player, wand);
            if (!findReservedFocus(player, wand).isEmpty()) {
                release(player, wand);
                playSound(player);
            }
        }
    }

    public static void migrateLegacyFocus(Player player, ItemStack wand) {
        if (player.level.isClientSide || wand.isEmpty() || !(wand.getItem() instanceof IWand)) {
            return;
        }
        SoulUsingItemHandler handler = SoulUsingItemHandler.get(wand);
        ItemStack legacy = handler.getStackInSlot(0);
        if (legacy.isEmpty() || !(legacy.getItem() instanceof IFocus)) {
            return;
        }
        ItemStack focus = legacy.copy();
        handler.setStackInSlot(0, ItemStack.EMPTY);
        setReservedBy(focus, null);
        boolean keepSelected = findReservedSlot(player, wand) == null;
        if (keepSelected) {
            UUID wandId = getOrCreateWandId(wand);
            setReservedBy(focus, wandId, renewBindToken(wand));
        }
        if (player.getInventory().getFreeSlot() >= 0) {
            player.getInventory().add(focus);
        }
        if (!focus.isEmpty()) {
            setReservedBy(focus, null);
            player.drop(focus, false);
        }
    }

    public static void tick(Player player) {
        /*if (!player.level.isClientSide) {
            List<FocusSlot> foci = collectFocuses(player);
            boolean anyReserved = false;
            for (FocusSlot focusSlot : foci) {
                if (getReservedBy(focusSlot.stack()) != null) {
                    anyReserved = true;
                    break;
                }
            }
            if (anyReserved) {
                Set<UUID> carried = carriedWandIds(player);
                Set<UUID> seen = new HashSet<>();
                for (FocusSlot focusSlot : foci) {
                    UUID owner = getReservedBy(focusSlot.stack());
                    if (owner != null && (!carried.contains(owner) || !seen.add(owner))) {
                        setReservedBy(focusSlot.stack(), null);
                        markChanged(player, focusSlot);
                    }
                }
            }
        }*/
    }

    public static ItemStack resolve(ItemStack wand, @Nullable LivingEntity holder) {
        if (holder instanceof Player player) {
            return findReservedFocus(player, wand);
        }
        return ItemStack.EMPTY;
    }

    public static void updateDisplayFocus(ItemStack wand, ItemStack focus) {
        String id = null;
        if (!focus.isEmpty()) {
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(focus.getItem());
            if (key != null) {
                id = key.toString();
            }
        }
        CompoundTag tag = wand.getTag();
        String current = tag != null && tag.contains(DISPLAY_FOCUS) ? tag.getString(DISPLAY_FOCUS) : null;
        if (id == null) {
            if (current != null) {
                tag.remove(DISPLAY_FOCUS);
            }
        } else if (!id.equals(current)) {
            wand.getOrCreateTag().putString(DISPLAY_FOCUS, id);
        }
    }

    public static ItemStack getDisplayFocus(ItemStack wand, ItemStack previous) {
        CompoundTag tag = wand.getTag();
        UUID wandId = getWandId(wand);
        if (tag == null || wandId == null || !tag.contains(DISPLAY_FOCUS)) {
            return ItemStack.EMPTY;
        }
        ResourceLocation key = ResourceLocation.tryParse(tag.getString(DISPLAY_FOCUS));
        Item item = key != null ? ForgeRegistries.ITEMS.getValue(key) : null;
        if (!(item instanceof IFocus)) {
            return ItemStack.EMPTY;
        }
        UUID token = getBindToken(wand);
        if (!previous.isEmpty() && previous.is(item) && isCurrentBinding(previous, wandId, token)) {
            return previous;
        }
        ItemStack display = new ItemStack(item);
        setReservedBy(display, wandId, token);
        return display;
    }

    public static boolean isInBag(Player player, ItemStack wand) {
        FocusSlot focusSlot = findReservedSlot(player, wand);
        return focusSlot != null && focusSlot.source() == Source.BAG;
    }

    private static void playSound(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSoundPacket(ModSounds.FOCUS_PICK.getHolder().get(), SoundSource.PLAYERS, serverPlayer.position().x, serverPlayer.position().y, serverPlayer.position().z, 1.0F, 1.0F, serverPlayer.level().getRandom().nextLong()));
        }
    }
}
