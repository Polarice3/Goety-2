package com.Polarice3.Goety.mixin;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.FocusReservation;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Based from @Iron431's codes "<a href="https://github.com/iron431/Irons-Spells-n-Spellbooks/blob/1.20.1/src/main/java/io/redspace/ironsspellbooks/mixin/ItemRendererMixin.java">...</a>".
 */
@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {

    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At(value = "HEAD"))
    public void renderFocusCooldown(Font font, ItemStack stack, int one, int two, @Nullable String string, CallbackInfo ci) {
        Item item = stack.getItem();
        GuiGraphics graphics = (GuiGraphics) (Object) this;
        LocalPlayer localplayer = Minecraft.getInstance().player;
        if (localplayer != null) {
            if (item instanceof IFocus && !FocusReservation.renderUndimmed && FocusReservation.isReserved(stack)) {
                int color = 0xbf000000;
                Map<UUID, UUID> carried = FocusReservation.carriedWandTokens(localplayer);
                UUID owner = FocusReservation.getReservedBy(stack);
                if (!carried.containsKey(owner)) {
                    color = 0xA0000000;
                } else if (!Objects.equals(carried.get(owner), FocusReservation.getBindToken(stack))) {
                    color = 0;
                }
                if (color != 0) {
                    graphics.fill(RenderType.guiOverlay(), one, two, one + 16, two + 16, color);
                }
            }
            if (item instanceof IWand && MainConfig.ShowWandCooldown.get()) {
                float f;
                if (IWand.getFocus(stack) != null && SEHelper.isOnCooldown(localplayer, IWand.getFocus(stack))) {
                    f = SEHelper.getCooldownPercent(localplayer, IWand.getFocus(stack));
                } else {
                    f = 0;
                }
                goety2_0_1_20_1$renderFocusCooldown(one, two, f);
            } else {
                float f;
                if (SEHelper.isOnCooldown(localplayer, stack)) {
                    f = SEHelper.getCooldownPercent(localplayer, stack);
                } else {
                    f = 0;
                }
                goety2_0_1_20_1$renderFocusCooldown(one, two, f);
            }
        }
    }


    @Unique
    private void goety2_0_1_20_1$renderFocusCooldown(int one, int two, float f) {
        if (f > 0.0F) {
            GuiGraphics self = (GuiGraphics) (Object) this;
            int i1 = two + Mth.floor(16.0F * (1.0F - f));
            int j1 = i1 + Mth.ceil(16.0F * f);
            self.fill(RenderType.guiOverlay(), one, i1, one + 16, j1, Integer.MAX_VALUE);
        }
    }
}
