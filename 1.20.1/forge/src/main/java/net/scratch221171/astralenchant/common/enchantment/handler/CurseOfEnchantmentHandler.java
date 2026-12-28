package net.scratch221171.astralenchant.common.enchantment.handler;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.GrindstoneEvent;
import net.scratch221171.astralenchant.common.event.ItemSetEnchantmentEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;

public class CurseOfEnchantmentHandler {
    public static boolean isCursed(ItemStack stack) {
        return AEUtil.getEnchantmentLevel(AEEnchantments.CURSE_OF_ENCHANTMENT, stack) > 0;
    }

    public static void cancelChange(ItemSetEnchantmentEvent event) {
        if (isCursed(event.getStack())) {
            event.setCanceled(true);
        }
    }

    public static void clearXp(GrindstoneEvent.OnTakeItem event) {
        // 下段だけに置いた場合もエンチャントは残るので、両方のスロットを見ないと経験値を無限に取り出せてしまう
        if (isCursed(event.getTopItem()) || isCursed(event.getBottomItem())) {
            event.setXp(0);
        }
    }

    public static void forceCancel(AnvilUpdateEvent event) {
        if (isCursed(event.getLeft())) {
            event.setCanceled(true);
        }
    }
}
