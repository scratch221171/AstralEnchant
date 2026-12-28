package net.scratch221171.astralenchant.compat.curios.handler;

import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.enchantment.handler.EssenceOfEnchantmentHandler;
import net.scratch221171.astralenchant.config.ServerConfig;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

public class CuriosEssenceOfEnchantmentHandler {

    public static void addCurioAttribute(CurioAttributeModifierEvent event) {
        var modifiers = event.getDefaultModifiers().modifiers();
        if (modifiers.isEmpty()) return;
        if (!ServerConfig.EnchantmentSettings.EssenceOfEnchantment.CURIOS_COMPAT.getAsBoolean()) return;
        ItemStack stack = event.getItemStack();
        int totalLevel = EssenceOfEnchantmentHandler.getTotalEnchantmentLevel(stack);

        for (var entry : modifiers) {
            var slotType = entry.slotType();
            // 同じidのmodifierが別の種類のスロットにも付いていることがあるので、idにスロット名を含める
            String slotName = String.join("_", slotType.id()).replaceAll("[^a-z0-9/._-]", "_");
            EssenceOfEnchantmentHandler.addModifier(
                    stack,
                    totalLevel,
                    entry.attributeHolder(),
                    (attribute, modifier) -> event.addModifier(attribute, modifier, slotType),
                    entry.modifier().id(),
                    slotName);
        }
    }
}
