package net.scratch221171.astralenchant.compat.curios.handler;

import net.scratch221171.astralenchant.common.enchantment.handler.EssenceOfEnchantmentHandler;
import net.scratch221171.astralenchant.config.ServerConfig;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

public class CuriosEssenceOfEnchantmentHandler {
    public static void addCurioAttribute(CurioAttributeModifierEvent event) {
        if (!ServerConfig.EnchantmentSettings.EssenceOfEnchantment.CURIOS_COMPAT.getAsBoolean()) return;
        EssenceOfEnchantmentHandler.addBonuses(
                event.getItemStack(),
                event.getOriginalModifiers().entries(),
                event::addModifier,
                event.getSlotContext().identifier());
    }
}
