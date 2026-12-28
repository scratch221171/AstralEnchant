package net.scratch221171.astralenchant.common.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.function.Supplier;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeMod;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.registry.AEAttributes;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.jetbrains.annotations.Nullable;

public class ArcaniumArmorItem extends AEArmorItem {
    public ArcaniumArmorItem(
            ArmorMaterial material, Type type, Properties properties, @Nullable String descKey, @Nullable Style style) {
        super(material, type, properties, descKey, style);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        var base = super.getAttributeModifiers(slot, stack);
        if (slot != type.getSlot()) return base;

        var builder = ImmutableMultimap.<Attribute, AttributeModifier>builder().putAll(base);
        switch (type) {
            case HELMET -> {
                put(builder, ForgeMod.BLOCK_REACH, 0.2, AttributeModifier.Operation.MULTIPLY_TOTAL);
                put(builder, ForgeMod.ENTITY_REACH, 0.2, AttributeModifier.Operation.MULTIPLY_TOTAL);
            }
            case CHESTPLATE -> {
                put(builder, AEAttributes.BLOCK_BREAK_SPEED, 0.2, AttributeModifier.Operation.MULTIPLY_TOTAL);
                put(builder, () -> Attributes.ATTACK_SPEED, 0.2, AttributeModifier.Operation.MULTIPLY_TOTAL);
            }
            case LEGGINGS -> {
                put(builder, () -> Attributes.MOVEMENT_SPEED, 0.2, AttributeModifier.Operation.MULTIPLY_TOTAL);
                put(builder, () -> Attributes.LUCK, 10, AttributeModifier.Operation.ADDITION);
            }
            case BOOTS -> {
                put(builder, ForgeMod.STEP_HEIGHT_ADDITION, 0.5, AttributeModifier.Operation.ADDITION);
                put(builder, AEAttributes.SAFE_FALL_DISTANCE, 2, AttributeModifier.Operation.ADDITION);
            }
        }
        return builder.build();
    }

    private void put(
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder,
            Supplier<Attribute> attribute,
            double amount,
            AttributeModifier.Operation operation) {
        String name = ModUtils.loc(type.getName()).toString();
        builder.put(attribute.get(), new AttributeModifier(AEUtil.modifierId(name), name, amount, operation));
    }
}
