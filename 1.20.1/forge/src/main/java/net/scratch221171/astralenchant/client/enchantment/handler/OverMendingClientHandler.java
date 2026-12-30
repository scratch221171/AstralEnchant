package net.scratch221171.astralenchant.client.enchantment.handler;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.scratch221171.astralenchant.common.component.AEItemData;
import net.scratch221171.astralenchant.common.enchantment.handler.OverMendingHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;

public class OverMendingClientHandler {
    public static void insertExtraDurabilityLine(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!AEItemData.hasExtraDurability(stack)) return;

        var line = Component.translatable("item.extra_durability")
                .withStyle(ChatFormatting.GRAY)
                .append(colored(AEItemData.getExtraDurability(stack)));
        // 過修繕を外しても残りは使えるが、もう増えないので上限は出さない
        int level = AEUtil.getEnchantmentLevel(AEEnchantments.OVER_MENDING, stack);
        if (level > 0) {
            line.append(Component.literal(" / ").withStyle(ChatFormatting.GRAY))
                    .append(colored(OverMendingHandler.maxExtra(level)));
        }
        event.getToolTip().add(line);
    }

    public static int getColor() {
        long time = System.currentTimeMillis();
        return Mth.color(0.4f, (float) (0.8f + 0.1f * Math.sin(time * 2 * Math.PI / 2048f)), 1);
    }

    private static Component colored(int value) {
        return Component.literal(String.valueOf(value)).withStyle(style -> style.withColor(getColor()));
    }
}
