package net.scratch221171.astralenchant.common.registry;

import java.util.EnumMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.scratch221171.astralenchant.ModUtils;

public class AEArmorMaterials {

    public static final TagKey<Item> REPAIRS_ARCANIUM_ARMOR =
            TagKey.create(Registries.ITEM, ModUtils.loc("repairs_arcanium_armor"));

    public static final ResourceKey<EquipmentAsset> ARCANIUM_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, ModUtils.loc("arcanium"));

    public static final ArmorMaterial ARCANIUM = new ArmorMaterial(
            15,
            Util.make(new EnumMap<>(ArmorType.class), map -> {
                map.put(ArmorType.BOOTS, 2);
                map.put(ArmorType.LEGGINGS, 5);
                map.put(ArmorType.CHESTPLATE, 6);
                map.put(ArmorType.HELMET, 2);
                map.put(ArmorType.BODY, 5);
            }),
            50,
            SoundEvents.ARMOR_EQUIP_GOLD,
            0f,
            0f,
            REPAIRS_ARCANIUM_ARMOR,
            ARCANIUM_ASSET);
}
