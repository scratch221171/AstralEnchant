package net.scratch221171.astralenchant.datagen.model;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.item.AEArmorItem;
import net.scratch221171.astralenchant.common.item.IEnchantmentKeeper;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AEItems;
import org.jspecify.annotations.NonNull;

public class AEModelProvider extends ModelProvider {
    // 平らなアイテムは、裏返すと左右が反転して見える。位置と大きさは、右手に持ったとき(minecraft:item/generated)と同じ
    private static final ModelTemplate MIRRORED_IN_LEFT_HAND = ModelTemplates.FLAT_ITEM
            .extend()
            .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, transform -> transform
                    .rotation(0, 90, -25)
                    .translation(1.13f, 3.2f, 1.13f)
                    .scale(0.68f))
            .transform(
                    ItemDisplayContext.THIRD_PERSON_LEFT_HAND,
                    transform ->
                            transform.rotation(0, 180, 0).translation(0, 3, 1).scale(0.55f))
            .build();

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
            if (entry.get() instanceof BlockItem || entry == AEItems.FAMILIAR_SPAWN_EGG) return;
            itemModels.generateFlatItem(entry.get(), templateOf(entry.get()));
        });
        itemModels.itemModelOutput.accept(
                AEItems.FAMILIAR_SPAWN_EGG.get(),
                ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(Items.VEX_SPAWN_EGG)));
    }

    private static ModelTemplate templateOf(Item item) {
        if (item == AEItems.ENDER_HAND.get()) return MIRRORED_IN_LEFT_HAND;
        boolean isTool = item instanceof IEnchantmentKeeper && !(item instanceof AEArmorItem);
        return isTool ? ModelTemplates.FLAT_HANDHELD_ITEM : ModelTemplates.FLAT_ITEM;
    }
}
