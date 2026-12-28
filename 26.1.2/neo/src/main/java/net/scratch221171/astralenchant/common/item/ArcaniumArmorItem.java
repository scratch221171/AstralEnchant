package net.scratch221171.astralenchant.common.item;

import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorType;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.registry.AEArmorMaterials;
import org.jspecify.annotations.Nullable;

public class ArcaniumArmorItem extends AEArmorItem {

    public ArcaniumArmorItem(Properties properties, @Nullable String descKey, @Nullable Style style) {
        super(properties, descKey, style);
    }

    /** 防具としての性質と、部位ごとの追加属性を設定する */
    public static Properties applyArmor(Properties properties, ArmorType type) {
        return properties
                .humanoidArmor(AEArmorMaterials.ARCANIUM, type)
                .attributes(createAttributes(type, AEArmorMaterials.ARCANIUM.createAttributes(type)));
    }

    private static ItemAttributeModifiers createAttributes(ArmorType type, ItemAttributeModifiers base) {
        return switch (type) {
            case HELMET ->
                base.withModifierAdded(
                                Attributes.BLOCK_INTERACTION_RANGE,
                                modifier(type, 0.2, Operation.ADD_MULTIPLIED_TOTAL),
                                EquipmentSlotGroup.HEAD)
                        .withModifierAdded(
                                Attributes.ENTITY_INTERACTION_RANGE,
                                modifier(type, 0.2, Operation.ADD_MULTIPLIED_TOTAL),
                                EquipmentSlotGroup.HEAD);
            case CHESTPLATE ->
                base.withModifierAdded(
                                Attributes.BLOCK_BREAK_SPEED,
                                modifier(type, 0.2, Operation.ADD_MULTIPLIED_TOTAL),
                                EquipmentSlotGroup.CHEST)
                        .withModifierAdded(
                                Attributes.ATTACK_SPEED,
                                modifier(type, 0.2, Operation.ADD_MULTIPLIED_TOTAL),
                                EquipmentSlotGroup.CHEST);
            case LEGGINGS ->
                base.withModifierAdded(
                                Attributes.MOVEMENT_SPEED,
                                modifier(type, 0.2, Operation.ADD_MULTIPLIED_TOTAL),
                                EquipmentSlotGroup.LEGS)
                        .withModifierAdded(
                                Attributes.LUCK, modifier(type, 10, Operation.ADD_VALUE), EquipmentSlotGroup.LEGS);
            case BOOTS ->
                base.withModifierAdded(
                                Attributes.STEP_HEIGHT,
                                modifier(type, 0.5, Operation.ADD_VALUE),
                                EquipmentSlotGroup.FEET)
                        .withModifierAdded(
                                Attributes.SAFE_FALL_DISTANCE,
                                modifier(type, 2, Operation.ADD_VALUE),
                                EquipmentSlotGroup.FEET);
            default -> base;
        };
    }

    private static AttributeModifier modifier(ArmorType type, double amount, Operation operation) {
        return new AttributeModifier(ModUtils.loc(type.getName()), amount, operation);
    }
}
