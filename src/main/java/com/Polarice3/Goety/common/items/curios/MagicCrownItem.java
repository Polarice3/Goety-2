package com.Polarice3.Goety.common.items.curios;

import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.utils.ModUUIDUtil;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

import java.util.UUID;

public class MagicCrownItem extends SingleStackItem {
    public SpellType spellType;

    public MagicCrownItem(SpellType spellType) {
        this(new Properties().stacksTo(1), spellType);
    }

    public MagicCrownItem(Properties properties, SpellType spellType) {
        super(properties);
        this.spellType = spellType;
    }

    public SpellType getSpellType() {
        return this.spellType;
    }

    @Override
    public boolean isEnderMask(ItemStack stack, Player player, EnderMan endermanEntity) {
        return this.spellType == SpellType.VOID;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> map = HashMultimap.create();
        map.put(Attributes.ARMOR, new AttributeModifier(ModUUIDUtil.createUUID("item.goety.magic_crown.armor"), "Magic Crown Armor", 2.0F, AttributeModifier.Operation.ADDITION));
        return map;
    }
}
