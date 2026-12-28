package net.scratch221171.astralenchant.common.util;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;

public interface EnchantmentLookups {
    HolderGetter<Item> items();

    HolderGetter<Attribute> attributes();

    HolderSet<Item> anyItems();
}
