package net.scratch221171.astralenchant.client.enchantment.handler;

import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;

public class OverloadClientHandler {

    public static void rainbowColor(ItemTooltipEvent event) {
        float baseHue = (System.currentTimeMillis() % 4000) / 4000f;
        EnchantmentNameColorizer.colorize(event, AEEnchantments.OVERLOAD, (index, length) -> {
            float hue = (baseHue - (float) index / length) % 1f;
            return java.awt.Color.HSBtoRGB(hue, 1f, 1f) & 0xFFFFFF;
        });
    }
}
