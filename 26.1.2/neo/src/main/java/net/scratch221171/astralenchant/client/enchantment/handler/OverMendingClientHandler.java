package net.scratch221171.astralenchant.client.enchantment.handler;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.scratch221171.astralenchant.common.enchantment.handler.OverMendingHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEDataComponents;
import net.scratch221171.astralenchant.common.util.AEUtil;

public class OverMendingClientHandler {

    public static void insertExtraDurabilityLine(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        long time = System.currentTimeMillis();
        int color = ARGB.colorFromFloat(1, 0.4f, (float) (0.8f + 0.1f * Math.sin(time * 2 * Math.PI / 2048f)), 1);
        if (stack.has(AEDataComponents.EXTRA_DURABILITY)) {
            var line = Component.translatable("item.extra_durability")
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(String.valueOf(stack.getOrDefault(AEDataComponents.EXTRA_DURABILITY, 0)))
                            .withColor(color));
            // 過修繕を外しても残りは使えるが、もう増えないので上限は出さない
            int level = AEUtil.getEnchantmentLevel(AEEnchantments.OVER_MENDING, stack);
            if (level > 0) {
                line.append(Component.literal(" / ").withStyle(ChatFormatting.GRAY))
                        .append(Component.literal(String.valueOf(OverMendingHandler.maxExtra(level)))
                                .withColor(color));
            }
            event.getToolTip().addLast(line);
        }
    }
}
