package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEEnchantmentRegistry;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.AttributeSentiment;
import net.scratch221171.astralenchant.config.ServerConfig;

public class EssenceOfEnchantmentHandler {
    public static void addBonuses(ItemAttributeModifierEvent event) {
        var stack = event.getItemStack();
        if (!stack.hasTag() || event.getModifiers().isEmpty()) return;
        int level = getLevel(stack);
        if (level <= 0) return;
        // 追加しながら回すと壊れるので、元の一覧を写しておく
        var modifiers = List.copyOf(event.getModifiers().entries());
        addBonuses(
                stack, level, modifiers, event::addModifier, event.getSlotType().getName());
    }

    /** modifiersの一つ一つに対して、エンチャントの合計レベルに応じたボーナスを追加する */
    public static void addBonuses(
            ItemStack stack,
            Collection<Map.Entry<Attribute, AttributeModifier>> modifiers,
            BiConsumer<Attribute, AttributeModifier> consumer,
            String slotName) {
        int level = getLevel(stack);
        if (level > 0) addBonuses(stack, level, modifiers, consumer, slotName);
    }

    private static void addBonuses(
            ItemStack stack,
            int level,
            Collection<Map.Entry<Attribute, AttributeModifier>> modifiers,
            BiConsumer<Attribute, AttributeModifier> consumer,
            String slotName) {
        int totalLevel = getTotalEnchantmentLevel(stack);
        if (totalLevel <= 0) return;
        double bonus = (double) totalLevel
                * level
                * ServerConfig.EnchantmentSettings.EssenceOfEnchantment.MULTIPLIER.getAsDouble()
                / 100;
        for (var entry : modifiers) {
            var amount =
                    switch (AttributeSentiment.of(entry.getKey())) {
                        case POSITIVE -> bonus; // *(1 + a)
                        case NEGATIVE -> -1 + 1 / (bonus + 1); // /(1 + a)
                        case NEUTRAL -> 0;
                    };
            if (amount == 0) continue;
            String name = ModUtils.loc("eoe_bonus_" + entry.getValue().getId() + "_" + slotName)
                    .toString();
            consumer.accept(
                    entry.getKey(),
                    new AttributeModifier(
                            AEUtil.modifierId(name), name, amount, AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    private static int getLevel(ItemStack stack) {
        return AEUtil.getEnchantmentLevel(AEEnchantments.ESSENCE_OF_ENCHANTMENT, stack);
    }

    public static int getTotalEnchantmentLevel(ItemStack stack) {
        var enchantments =
                ServerConfig.EnchantmentSettings.EssenceOfEnchantment.INCLUDE_OVERLOAD_IN_TOTAL.getAsBoolean()
                        ? stack.getAllEnchantments()
                        : EnchantmentHelper.deserializeEnchantments(stack.getEnchantmentTags());
        var self = AEEnchantmentRegistry.get(AEEnchantments.ESSENCE_OF_ENCHANTMENT);
        int totalLevel = 0;
        for (var entry : enchantments.entrySet()) {
            if (entry.getKey() != self) totalLevel += entry.getValue();
        }
        return Math.min(ServerConfig.EnchantmentSettings.EssenceOfEnchantment.MAX_TOTAL_LEVEL.getAsInt(), totalLevel);
    }
}
