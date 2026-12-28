package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.IAttributeSentimentExtension;
import net.scratch221171.astralenchant.config.ServerConfig;
import org.apache.commons.lang3.function.TriConsumer;

public class EssenceOfEnchantmentHandler {

    public static BiConsumer<Holder<Attribute>, AttributeModifier> wrapConsumer(
            ItemStack stack, BiConsumer<Holder<Attribute>, AttributeModifier> original, String slotName) {
        return new BiConsumer<>() {
            private boolean resolved;
            private int totalLevel;
            private int level;

            @Override
            public void accept(Holder<Attribute> attribute, AttributeModifier modifier) {
                // 最初の modifier が来たときに一度だけ調べる
                if (!resolved) {
                    totalLevel = stack.isEmpty() ? 0 : getTotalEnchantmentLevel(stack);
                    level = totalLevel > 0 ? getLevel(stack) : 0;
                    resolved = true;
                }
                addBonus(level, totalLevel, attribute, original, modifier.id(), slotName);
                original.accept(attribute, modifier);
            }
        };
    }

    public static TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> wrapConsumer(
            ItemStack stack,
            TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> original,
            String slotName) {
        // 追加分は、元のmodifierと同じ表示方法に従う
        return new TriConsumer<>() {
            private ItemAttributeModifiers.Display display;
            private final BiConsumer<Holder<Attribute>, AttributeModifier> wrapped = wrapConsumer(
                    stack, (attribute, modifier) -> original.accept(attribute, modifier, display), slotName);

            @Override
            public void accept(
                    Holder<Attribute> attribute, AttributeModifier modifier, ItemAttributeModifiers.Display display) {
                this.display = display;
                wrapped.accept(attribute, modifier);
            }
        };
    }

    public static void addModifier(
            ItemStack stack,
            int totalLevel,
            Holder<Attribute> attribute,
            BiConsumer<Holder<Attribute>, AttributeModifier> consumer,
            Identifier id,
            String slotName) {
        if (stack.isEmpty() || totalLevel <= 0) return;
        addBonus(getLevel(stack), totalLevel, attribute, consumer, id, slotName);
    }

    private static void addBonus(
            int level,
            int totalLevel,
            Holder<Attribute> attribute,
            BiConsumer<Holder<Attribute>, AttributeModifier> consumer,
            Identifier id,
            String slotName) {
        if (level <= 0) return;
        var newId = ModUtils.loc("eoe_bonus_" + id.getNamespace() + "_" + id.getPath() + "_" + slotName);
        var sentiment = ((IAttributeSentimentExtension) attribute.value()).astralenchant$getSentiment();
        AttributeModifier newModifier;
        var multiplier = ServerConfig.EnchantmentSettings.EssenceOfEnchantment.MULTIPLIER.getAsDouble();
        switch (sentiment) {
            // *(1 + a)
            case POSITIVE ->
                newModifier = new AttributeModifier(
                        newId, totalLevel * level * multiplier / 100f, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            // /(1 + a)
            case NEGATIVE ->
                newModifier = new AttributeModifier(
                        newId,
                        -1 + 1 / (totalLevel * level * multiplier / 100f + 1),
                        AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            default -> {
                return;
            }
        }

        consumer.accept(attribute, newModifier);
    }

    private static int getLevel(ItemStack stack) {
        return AEUtil.getEnchantmentLevel(AEEnchantments.ESSENCE_OF_ENCHANTMENT, stack);
    }

    public static int getTotalEnchantmentLevel(ItemStack stack) {
        int totalLevel = 0;
        var enchantments =
                ServerConfig.EnchantmentSettings.EssenceOfEnchantment.INCLUDE_OVERLOAD_IN_TOTAL.getAsBoolean()
                        ? AEUtil.getAllEnchantments(stack).entrySet()
                        : stack.getTagEnchantments().entrySet();
        for (var entry : enchantments) {
            if (!entry.getKey().is(AEEnchantments.ESSENCE_OF_ENCHANTMENT)) {
                totalLevel += entry.getIntValue();
            }
        }
        return Math.min(ServerConfig.EnchantmentSettings.EssenceOfEnchantment.MAX_TOTAL_LEVEL.getAsInt(), totalLevel);
    }
}
