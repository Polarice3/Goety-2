package com.Polarice3.Goety.common.ritual;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.common.blocks.entities.DarkAltarBlockEntity;
import com.Polarice3.Goety.common.crafting.RitualRecipe;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.config.MainConfig;
import com.Polarice3.Goety.utils.FocusReservation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;

import java.util.Map;
import java.util.UUID;

public class CraftItemRitual extends Ritual{

    public CraftItemRitual(RitualRecipe recipe) {
        super(recipe);
    }

    @Override
    public void finish(Level world, BlockPos blockPos, DarkAltarBlockEntity tileEntity,
                       Player castingPlayer, ItemStack activationItem) {
        super.finish(world, blockPos, tileEntity, castingPlayer, activationItem);

        ItemStack result = this.recipe.getResultItem(world.registryAccess()).copy();

        if (activationItem.getItem() instanceof IWand && result.getItem() instanceof IWand){
            SoulUsingItemHandler initWand = SoulUsingItemHandler.get(activationItem);
            SoulUsingItemHandler resultWand = SoulUsingItemHandler.get(result);

            resultWand.setStackInSlot(0, initWand.getStackInSlot(0));
            UUID wandId = FocusReservation.getWandId(activationItem);
            if (wandId != null) {
                result.getOrCreateTag().putUUID(FocusReservation.WAND_ID, wandId);
                UUID token = FocusReservation.getBindToken(activationItem);
                if (token != null) {
                    result.getOrCreateTag().putUUID(FocusReservation.BIND_TOKEN, token);
                }
            }
        }
        if (MainConfig.RitualCraftEnchant.get()) {
            if (activationItem.isEnchanted()) {
                Map<Enchantment, Integer> enchants = EnchantmentHelper.getEnchantments(activationItem);
                for (Enchantment enchantment : enchants.keySet()) {
                    if (enchantment != null && enchantment.canEnchant(result)) {
                        enchants.put(enchantment, enchants.get(enchantment));
                        EnchantmentHelper.setEnchantments(enchants, result);
                    }
                }
            }
        }
        if (MainConfig.RitualCraftDamage.get()) {
            if (result.isDamageableItem()) {
                float percent = 1.0F - (float) (activationItem.getMaxDamage() - activationItem.getDamageValue()) / activationItem.getMaxDamage();
                int damage = (int) (result.getMaxDamage() * percent);
                result.setDamageValue(damage);
            }
        }
        activationItem.shrink(1);
        result.onCraftedBy(world, castingPlayer, 1);
        IItemHandler handler = tileEntity.itemStackHandler.orElseThrow(RuntimeException::new);
        handler.insertItem(0, result, false);
    }
}
