package net.scratch221171.astralenchant.common.recipe.handler;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;

public class GrindstoneShardHandler {

    /** エンチャント本を燃やしたときと同じく、1個のアイテムから1個 */
    public static int countShards(ItemStack top, ItemStack bottom) {
        if (isLocked(top) || isLocked(bottom)) return 0;
        return (hasRemovableEnchantment(top) ? 1 : 0) + (hasRemovableEnchantment(bottom) ? 1 : 0);
    }

    private static boolean isLocked(ItemStack stack) {
        return AEUtil.getEnchantmentLevel(AEEnchantments.CURSE_OF_ENCHANTMENT, stack) > 0;
    }

    private static boolean hasRemovableEnchantment(ItemStack stack) {
        return EnchantmentHelper.getEnchantments(stack).keySet().stream()
                .anyMatch(enchantment -> !enchantment.isCurse());
    }
}
