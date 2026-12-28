package net.scratch221171.astralenchant.common.registry;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.scratch221171.astralenchant.ModUtils;
import org.jetbrains.annotations.NotNull;

public enum AEArmorMaterials implements ArmorMaterial {
    ARCANIUM;

    // バニラの防具と同じ、部位ごとの基本耐久
    private static final Map<ArmorItem.Type, Integer> BASE_DURABILITY =
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.BOOTS, 13);
                map.put(ArmorItem.Type.LEGGINGS, 15);
                map.put(ArmorItem.Type.CHESTPLATE, 16);
                map.put(ArmorItem.Type.HELMET, 11);
            });
    private static final Map<ArmorItem.Type, Integer> DEFENSE = Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
        map.put(ArmorItem.Type.BOOTS, 2);
        map.put(ArmorItem.Type.LEGGINGS, 5);
        map.put(ArmorItem.Type.CHESTPLATE, 6);
        map.put(ArmorItem.Type.HELMET, 2);
    });

    @Override
    public int getDurabilityForType(ArmorItem.@NotNull Type type) {
        return BASE_DURABILITY.get(type) * 15;
    }

    @Override
    public int getDefenseForType(ArmorItem.@NotNull Type type) {
        return DEFENSE.get(type);
    }

    @Override
    public int getEnchantmentValue() {
        return 50;
    }

    @Override
    public @NotNull SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_GOLD;
    }

    @Override
    public @NotNull Ingredient getRepairIngredient() {
        return Ingredient.of(AEItems.ARCANIUM_INGOT.get());
    }

    @Override
    public @NotNull String getName() {
        return ModUtils.loc("arcanium").toString();
    }

    @Override
    public float getToughness() {
        return 0f;
    }

    @Override
    public float getKnockbackResistance() {
        return 0f;
    }
}
