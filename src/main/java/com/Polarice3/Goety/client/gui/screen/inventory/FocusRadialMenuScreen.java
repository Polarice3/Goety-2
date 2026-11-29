package com.Polarice3.Goety.client.gui.screen.inventory;

import com.Polarice3.Goety.Goety;
import com.Polarice3.Goety.client.events.ClientEvents;
import com.Polarice3.Goety.client.gui.radial.*;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.common.network.ModNetwork;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusPacket;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusTwoPacket;
import com.Polarice3.Goety.init.ModKeybindings;
import com.Polarice3.Goety.utils.FocusReservation;
import com.Polarice3.Goety.utils.TotemFinder;
import com.Polarice3.Goety.utils.WandUtil;
import com.google.common.collect.Lists;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;

import java.util.List;
/**
 * Radial Menu as a whole based of @gigaherz Toolbelt codes: <a href="https://github.com/gigaherz/ToolBelt/blob/master/src/main/java/dev/gigaherz/toolbelt/client/RadialMenuScreen.java">...</a>
 * */
@Mod.EventBusSubscriber(Dist.CLIENT)
public class FocusRadialMenuScreen extends Screen {
    private ItemStack stackEquipped;
    private ItemStack bagEquipped;
    private boolean needsRecheckStacks = true;
    private final List<ItemStackRadialMenuItem> cachedMenuItems = Lists.newArrayList();
    private final GenericRadialMenu menu;
    private IItemHandler focusBagHandler;
    private TextRadialMenuItem insertMenuItem;
    private TextRadialMenuItem extractMenuItem;

    public FocusRadialMenuScreen() {
        super(Component.literal("FOCUS RADIAL MENU"));

        this.stackEquipped = TotemFinder.findBag(Minecraft.getInstance().player);
        this.focusBagHandler = this.stackEquipped.getCount() > 0 ? FocusBagItemHandler.get(this.stackEquipped) : null;
        this.bagEquipped = TotemFinder.findBag(Minecraft.getInstance().player);
        this.menu = new GenericRadialMenu(Minecraft.getInstance(), Goety.location("textures/gui/focus_wheel.png"), new IRadialMenuHost() {
            @Override
            public void renderTooltip(GuiGraphics matrixStack, ItemStack stack, int mouseX, int mouseY) {
                matrixStack.renderTooltip(font, stack, mouseX, mouseY);
            }

            @Override
            public Screen getScreen() {
                return FocusRadialMenuScreen.this;
            }

            @Override
            public Font getFontRenderer() {
                return font;
            }

        }) {
            @Override
            public void onClickOutside() {
                close();
            }
        };
        this.insertMenuItem = new TextRadialMenuItem(this.menu, Component.empty());
        this.extractMenuItem = new TextRadialMenuItem(this.menu, Component.empty());
        this.insertMenuItem.setVisible(false);
        this.extractMenuItem.setVisible(false);
    }

    @SubscribeEvent
    public static void overlayEvent(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay() != VanillaGuiOverlay.CROSSHAIR.type())
            return;

        if (Minecraft.getInstance().screen instanceof FocusRadialMenuScreen) {
            event.setCanceled(true);
        }
    }

    @Override
    public void removed() {
        super.removed();
        ClientEvents.wipeOpen();
    }

    private static boolean hasNoFocus(Player player) {
        return FocusReservation.collectFocuses(player).isEmpty() && WandUtil.findFocus(player).isEmpty() && !hasSocketedItem(player);
    }

    private static boolean hasSocketedItem(Player player) {
        ItemStack wand = WandUtil.findWand(player);
        if (wand.isEmpty()) {
            return false;
        }
        IItemHandler handler = wand.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        return handler instanceof SoulUsingItemHandler soulHandler && !soulHandler.getStackInSlot(0).isEmpty();
    }

    @Override
    public void tick() {
        super.tick();

        this.menu.tick();

        Player player = Minecraft.getInstance().player;
        if (player != null && player.isAlive()) {
            boolean noFocus = hasNoFocus(player);

            if (this.menu.isClosed() || noFocus) {
                Minecraft.getInstance().setScreen(null);
                ClientEvents.wipeOpen();
            }

            if (!this.menu.isReady() || noFocus) {
                return;
            }

            ItemStack bag = TotemFinder.findBag(player);
            if (this.bagEquipped != bag) {
                this.bagEquipped = bag;
                this.needsRecheckStacks = true;
            }

            if (ModKeybindings.wandCircle() != null) {
                if (!ClientEvents.isKeyDown(ModKeybindings.wandCircle())) {
                    processClick();
                }
            }
        } else {
            Minecraft.getInstance().setScreen(null);
            ClientEvents.wipeOpen();
        }
    }

    @Override
    public boolean mouseReleased(double p_94722_, double p_94723_, int p_94724_) {
        processClick();
        return super.mouseReleased(p_94722_, p_94723_, p_94724_);
    }

    protected void processClick() {
        this.menu.clickItem();
    }

    @Override
    public void render(GuiGraphics matrixStack, int mouseX, int mouseY, float partialTicks) {
        matrixStack.pose().pushPose();
        super.render(matrixStack, mouseX, mouseY, partialTicks);
        matrixStack.pose().popPose();

        Player player = Minecraft.getInstance().player;

        if (player != null && player.isAlive()) {
            if (hasNoFocus(player)) {
                return;
            }

            ItemStack wand = WandUtil.findWand(player);

            if (needsRecheckStacks) {
                this.cachedMenuItems.clear();
                for (FocusReservation.FocusSlot focusSlot : FocusReservation.collectFocuses(player)) {
                    ItemStack inSlot = focusSlot.source() == FocusReservation.Source.INVENTORY ? player.getInventory().getItem(focusSlot.slot()) : focusSlot.stack();
                    boolean locked = FocusReservation.isLockedForWand(player, inSlot, wand);
                    ItemStackRadialMenuItem item = new ItemStackRadialMenuItem(menu, focusSlot.slot(), inSlot, Component.translatable("tooltip.goety.focusBag.empty")) {
                        @Override
                        public boolean onClick() {
                            return FocusRadialMenuScreen.this.trySelect(focusSlot.source(), getSlot(), locked);
                        }

                        @Override
                        public void draw(DrawingContext context) {
                            FocusReservation.renderUndimmed = !locked;
                            try {
                                super.draw(context);
                            } finally {
                                FocusReservation.renderUndimmed = true;
                            }
                        }
                    };
                    item.setHighlighted(FocusReservation.isReservedBy(inSlot, wand));
                    item.setUnselectable(locked);
                    item.setVisible(inSlot.getCount() > 0);
                    this.cachedMenuItems.add(item);
                }

                this.menu.clear();
                this.menu.addAll(this.cachedMenuItems);

                this.needsRecheckStacks = false;
            }

            ItemStack focus = WandUtil.findFocus(player);
            this.menu.setCentralItem(focus.isEmpty() ? ItemStack.EMPTY : focus);

            FocusReservation.renderUndimmed = true;
            try {
                this.menu.draw(matrixStack, partialTicks, mouseX, mouseY);
            } finally {
                FocusReservation.renderUndimmed = false;
            }
        } else {
            this.menu.close();
        }
    }

    private boolean trySelect(FocusReservation.Source source, int slotNumber, boolean locked) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            ItemStack inHand = WandUtil.findWand(player);

            if (locked) {
                player.displayClientMessage(Component.translatable("info.goety.focus.reserved_other"), true);
            } else if (inHand.getCount() > 0) {
                if (source == FocusReservation.Source.BAG) {
                    ModNetwork.sendToServer(new CSwapFocusPacket(slotNumber));
                } else {
                    ModNetwork.sendToServer(new CSwapFocusTwoPacket(slotNumber));
                }
            }
        }

        this.menu.close();
        return true;
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }
}
/*
 * Copyright (c) 2015, David Quintana <gigaherz@gmail.com>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *     * Redistributions of source code must retain the above copyright
 *       notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above copyright
 *       notice, this list of conditions and the following disclaimer in the
 *       documentation and/or other materials provided with the distribution.
 *     * Neither the name of the author nor the
 *       names of the contributors may be used to endorse or promote products
 *       derived from this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY
 * DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */