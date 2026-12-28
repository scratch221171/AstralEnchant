package net.scratch221171.astralenchant.datagen.model;

import java.util.function.BiConsumer;
import net.minecraft.client.data.models.EquipmentAssetProvider;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.scratch221171.astralenchant.common.registry.AEArmorMaterials;
import org.jspecify.annotations.NonNull;

public class AEEquipmentAssetProvider extends EquipmentAssetProvider {
    public AEEquipmentAssetProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(@NonNull BiConsumer<ResourceKey<EquipmentAsset>, EquipmentClientInfo> output) {
        output.accept(
                AEArmorMaterials.ARCANIUM_ASSET,
                EquipmentClientInfo.builder()
                        .addHumanoidLayers(AEArmorMaterials.ARCANIUM_ASSET.identifier())
                        .build());
    }
}
