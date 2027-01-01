package net.scratch221171.astralenchant.common.enchantment.handler;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.enchantment.WrenchAvailability;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.util.AEUtil;

public class EngineeringHandler {

    /** タグの判定はとても頻繁に行われるので、レンチのタグでなければすぐに終わる。TagKeyは同じものが使い回される */
    public static boolean isWrench(ItemStack stack, TagKey<Item> tag) {
        return isWrenchTag(tag)
                && WrenchAvailability.isPresent()
                && AEUtil.getEnchantmentLevel(AEEnchantments.ENGINEERING, stack) > 0;
    }

    // 他のタグを含むタグからは元のタグを辿れないので、レンチのタグを含むものも並べる
    private static boolean isWrenchTag(TagKey<Item> tag) {
        return tag == AETags.Items.TOOLS_WRENCH
                || tag == AETags.Items.WRENCHES
                || tag == AETags.Items.MEKANISM_CONFIGURATORS
                || tag == AETags.Items.IMMERSIVE_ENGINEERING_HAMMERS;
    }
}
