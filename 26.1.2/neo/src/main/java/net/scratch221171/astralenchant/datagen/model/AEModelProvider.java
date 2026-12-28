package net.scratch221171.astralenchant.datagen.model;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AEItems;
import org.jspecify.annotations.NonNull;

public class AEModelProvider extends ModelProvider {
    public AEModelProvider(PackOutput output) {
        super(output, Constants.MODID);
    }

    @Override
    protected void registerModels(@NonNull BlockModelGenerators blockModels, @NonNull ItemModelGenerators itemModels) {
        blockModels.createTrivialCube(AEBlocks.ARCANIUM_BLOCK.get());
        blockModels.createTrivialBlock(
                AEBlocks.ENCHANTERS_WORKBENCH.get(),
                TexturedModel.createDefault(
                        block -> new TextureMapping()
                                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"))
                                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(Blocks.OAK_PLANKS))
                                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top")),
                        ModelTemplates.CUBE_BOTTOM_TOP));

        AEItems.REGISTER.getEntries().forEach(entry -> {
            if (!(entry.get() instanceof BlockItem)) itemModels.generateFlatItem(entry.get(), ModelTemplates.FLAT_ITEM);
        });
    }
}
