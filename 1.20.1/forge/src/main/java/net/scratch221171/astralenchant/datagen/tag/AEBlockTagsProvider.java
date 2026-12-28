package net.scratch221171.astralenchant.datagen.tag;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import org.jetbrains.annotations.NotNull;

public class AEBlockTagsProvider extends BlockTagsProvider {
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
    }
}
