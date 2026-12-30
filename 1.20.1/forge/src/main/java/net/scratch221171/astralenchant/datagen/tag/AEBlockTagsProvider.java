package net.scratch221171.astralenchant.datagen.tag;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import org.jetbrains.annotations.NotNull;

public class AEBlockTagsProvider extends BlockTagsProvider {
    // Immersive Engineeringの複数ブロックの機械は、設置するときにアイテムのデータを読み込まないので、保存しても中身が戻らない
    private static final List<String> FEATHER_TOUCH_IGNORED = List.of(
            "immersiveengineering:alu_post",
            "immersiveengineering:blastfurnace_preheater",
            "immersiveengineering:circuit_table",
            "immersiveengineering:cloche",
            "immersiveengineering:current_transformer",
            "immersiveengineering:feedthrough",
            "immersiveengineering:fluid_pump",
            "immersiveengineering:sample_drill",
            "immersiveengineering:steel_post",
            "immersiveengineering:tesla_coil",
            "immersiveengineering:transformer",
            "immersiveengineering:transformer_hv",
            "immersiveengineering:treated_post",
            "immersiveengineering:turret_chem",
            "immersiveengineering:turret_gun",
            "immersiveengineering:watermill",
            "immersiveengineering:windmill",
            "immersiveengineering:workbench");

    public AEBlockTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Constants.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider lookupProvider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(AEBlocks.ARCANIUM_BLOCK.get())
                .add(AEBlocks.ENCHANTERS_WORKBENCH.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(AEBlocks.ARCANIUM_BLOCK.get());
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(AEBlocks.ENCHANTERS_WORKBENCH.get());

        tag(AETags.Blocks.STORAGE_BLOCKS_ARCANIUM).add(AEBlocks.ARCANIUM_BLOCK.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).addTag(AETags.Blocks.STORAGE_BLOCKS_ARCANIUM);

        var ignored = tag(AETags.Blocks.FEATHER_TOUCH_IGNORED);
        FEATHER_TOUCH_IGNORED.forEach(id -> ignored.addOptional(new ResourceLocation(id)));
    }
}
