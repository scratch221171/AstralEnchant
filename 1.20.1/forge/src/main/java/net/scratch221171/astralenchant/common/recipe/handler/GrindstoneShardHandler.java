package net.scratch221171.astralenchant.common.recipe.handler;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;

public class GrindstoneShardHandler {

    /** 本は燃やして欠片にする。砥石では本も経験値も戻るので、欠片まで出すと無限に稼げる */
    public static int countShards(ItemStack top, ItemStack bottom) {
        if (isLocked(top) || isLocked(bottom)) return 0;
        return (dropsShard(top) ? 1 : 0) + (dropsShard(bottom) ? 1 : 0);
    }

    private static boolean isLocked(ItemStack stack) {
        return AEUtil.getEnchantmentLevel(AEEnchantments.CURSE_OF_ENCHANTMENT, stack) > 0;
    }

    private static boolean dropsShard(ItemStack stack) {
        if (stack.is(Items.ENCHANTED_BOOK)) return false;
        return EnchantmentHelper.getEnchantments(stack).keySet().stream()
                .anyMatch(enchantment -> !enchantment.isCurse());
    }
}
