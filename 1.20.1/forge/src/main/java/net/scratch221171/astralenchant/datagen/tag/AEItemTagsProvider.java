package net.scratch221171.astralenchant.datagen.tag;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEItems;
import org.jetbrains.annotations.NotNull;

public class AEItemTagsProvider extends ItemTagsProvider {
    public AEItemTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            CompletableFuture<TagLookup<Block>> blockTags,
            ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, Constants.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        tag(AETags.Items.GEMS_ARCANE_QUARTZ).add(AEItems.ARCANE_QUARTZ.get());
        tag(Tags.Items.GEMS).addTag(AETags.Items.GEMS_ARCANE_QUARTZ);

        tag(AETags.Items.QUARTZES)
                .addTag(Tags.Items.GEMS_QUARTZ)
                .addOptionalTag(AETags.Items.GEMS_CERTUS_QUARTZ.location());

        tag(AETags.Items.KNOWN_WRENCHES)
                .addOptionalTag(AETags.Items.TOOLS_WRENCH.location())
                .addOptionalTag(AETags.Items.WRENCHES.location())
                .addOptionalTag(AETags.Items.TOOLS_WRENCHES.location())
                .addOptionalTag(AETags.Items.MEKANISM_CONFIGURATORS.location())
                .addOptionalTag(AETags.Items.IMMERSIVE_ENGINEERING_HAMMERS.location())
                .addOptional(new ResourceLocation("thermal", "wrench"))
                .addOptional(new ResourceLocation("refinedstorage", "wrench"));

        tag(AETags.Items.GEMS_LUMINITE).add(AEItems.LUMINITE.get());
        tag(Tags.Items.GEMS).addTag(AETags.Items.GEMS_LUMINITE);

        tag(AETags.Items.DUSTS_ARCANE_QUARTZ).add(AEItems.ARCANE_QUARTZ_DUST.get());
        tag(Tags.Items.DUSTS).addTag(AETags.Items.DUSTS_ARCANE_QUARTZ);

        tag(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ).add(AEItems.ARCANE_QUARTZ_TINY_DUST.get());
        tag(AETags.Items.TINY_DUSTS).addTag(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ);

        tag(AETags.Items.INGOTS_ARCANIUM).add(AEItems.ARCANIUM_INGOT.get());
        tag(Tags.Items.INGOTS).addTag(AETags.Items.INGOTS_ARCANIUM);

        tag(Tags.Items.BONES).add(AEItems.ROTTEN_BONE.get());

        copy(AETags.Blocks.STORAGE_BLOCKS_ARCANIUM, AETags.Items.STORAGE_BLOCKS_ARCANIUM);
        tag(Tags.Items.STORAGE_BLOCKS).addTag(AETags.Items.STORAGE_BLOCKS_ARCANIUM);

        tag(ItemTags.TRIMMABLE_ARMOR)
                .add(
                        AEItems.ARCANIUM_HELMET.get(),
                        AEItems.ARCANIUM_CHESTPLATE.get(),
                        AEItems.ARCANIUM_LEGGINGS.get(),
                        AEItems.ARCANIUM_BOOTS.get());
        tag(Tags.Items.ARMORS_HELMETS).add(AEItems.ARCANIUM_HELMET.get());
        tag(Tags.Items.ARMORS_CHESTPLATES).add(AEItems.ARCANIUM_CHESTPLATE.get());
        tag(Tags.Items.ARMORS_LEGGINGS).add(AEItems.ARCANIUM_LEGGINGS.get());
        tag(Tags.Items.ARMORS_BOOTS).add(AEItems.ARCANIUM_BOOTS.get());

        tag(ItemTags.SWORDS).add(AEItems.ARCANIUM_SWORD.get());
        tag(ItemTags.PICKAXES).add(AEItems.ARCANIUM_PICKAXE.get());
        tag(ItemTags.AXES).add(AEItems.ARCANIUM_AXE.get());
        tag(ItemTags.SHOVELS).add(AEItems.ARCANIUM_SHOVEL.get());
        tag(ItemTags.HOES).add(AEItems.ARCANIUM_HOE.get());
        tag(ItemTags.CLUSTER_MAX_HARVESTABLES).add(AEItems.ARCANIUM_PICKAXE.get());
    }
}
