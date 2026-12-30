package net.scratch221171.astralenchant.common.recipe.handler;

import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEItems;
import net.scratch221171.astralenchant.common.util.AEUtil;

public class GrindstoneShardHandler {

    /** エンチャント本を燃やしたときと同じく、1個のアイテムから1個 */
    public static void dropShards(GrindstoneEvent.OnTakeItem event) {
        ItemStack top = event.getTopItem();
        ItemStack bottom = event.getBottomItem();
        if (isLocked(top) || isLocked(bottom)) return;

        int count = (hasRemovableEnchantment(top) ? 1 : 0) + (hasRemovableEnchantment(bottom) ? 1 : 0);
        if (count == 0) return;
        event.getContainerAccess()
                .execute((level, pos) -> Containers.dropItemStack(
                        level, pos.getX(), pos.getY() + 1, pos.getZ(), AEItems.ENCHANTMENT_SHARD.toStack(count)));
    }

    private static boolean isLocked(ItemStack stack) {
        return AEUtil.getEnchantmentLevel(AEEnchantments.CURSE_OF_ENCHANTMENT, stack) > 0;
    }

    private static boolean hasRemovableEnchantment(ItemStack stack) {
        return EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet().stream()
                .anyMatch(enchantment -> !enchantment.is(EnchantmentTags.CURSE));
    }
}
