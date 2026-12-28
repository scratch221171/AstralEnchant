package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.CommonUtil;

/** 復調や無窮の食欲のような、属性を変化させるエンチャントの効果。1.21以降ではエンチャントのデータだけで実現されている。 */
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
                event.addModifier(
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
}
