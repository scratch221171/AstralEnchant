package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.CommonUtil;

public class AttributeEffectHandler {
    private static final List<ResourceKey<Enchantment>> TARGETS = AEEnchantments.getAll().stream()
            .filter(key -> !AEEnchantments.getDefinition(key).attributeEffects().isEmpty())
            .toList();

    public static void addModifiers(ItemAttributeModifierEvent event) {
        var stack = event.getItemStack();
        if (!stack.hasTag()) return;
        for (var key : TARGETS) {
            var definition = AEEnchantments.getDefinition(key);
            if (!definition.slots().contains(event.getSlotType())) continue;
            int level = AEUtil.getEnchantmentLevel(key, stack);
            if (level <= 0) continue;
            String name = CommonUtil.getLangKey(key);
            for (var effect : definition.attributeEffects()) {
                var attribute =
                        ForgeRegistries.ATTRIBUTES.getValue(effect.attribute().location());
                if (attribute == null) continue;
                addModifier(
                        event,
                        attribute,
                        new AttributeModifier(
                                AEUtil.modifierId(
                                        name + "/" + event.getSlotType().getName()),
                                name,
                                effect.amount().applyAsDouble(level),
                                effect.operation()));
            }
        }
    }

    /**
     * イベントで値を一つでも足すと、同じIDの値は最初の一つしか残らない。
     * GregTechの防具のように、同じIDの値を重ねて上書きするものは、元と同じく最後の値が効くようにする
     */
    static void addModifier(ItemAttributeModifierEvent event, Attribute attribute, AttributeModifier modifier) {
        var originals = List.copyOf(event.getModifiers().entries());
        event.addModifier(attribute, modifier);
        if (event.getModifiers().size() > originals.size()) return;
        for (var original : originals) {
            event.removeModifier(original.getKey(), original.getValue());
            event.addModifier(original.getKey(), original.getValue());
        }
    }
}
