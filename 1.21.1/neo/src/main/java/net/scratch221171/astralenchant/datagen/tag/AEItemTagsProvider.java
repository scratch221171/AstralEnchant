package net.scratch221171.astralenchant.datagen.tag;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEItems;
import org.jspecify.annotations.NonNull;

public class AEItemTagsProvider extends ItemTagsProvider {
    public AEItemTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            CompletableFuture<TagLookup<Block>> blockTags) {
        super(output, lookupProvider, blockTags, Constants.MODID, null);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider provider) {
        tag(AETags.Items.GEMS_ARCANE_QUARTZ).add(AEItems.ARCANE_QUARTZ.get());
        tag(Tags.Items.GEMS).addTag(AETags.Items.GEMS_ARCANE_QUARTZ);

        tag(AETags.Items.QUARTZES)
                .addOptionalTag(Tags.Items.GEMS_QUARTZ)
                .addOptionalTag(AETags.Items.GEMS_CERTUS_QUARTZ);

        tag(AETags.Items.KNOWN_WRENCHES)
                .addOptionalTag(AETags.Items.TOOLS_WRENCH)
                .addOptionalTag(AETags.Items.WRENCHES)
                .addOptionalTag(AETags.Items.MEKANISM_CONFIGURATORS)
                .addOptionalTag(AETags.Items.IMMERSIVE_ENGINEERING_HAMMERS)
                .addOptional(ResourceLocation.fromNamespaceAndPath("logisticsnetworks", "wrench"));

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

        tag(AETags.Items.ELECTRIFICATION_ENCHANTABLE)
                .addOptionalTag(ItemTags.MINING_LOOT_ENCHANTABLE)
                .addOptionalTag(ItemTags.WEAPON_ENCHANTABLE)
                .addOptionalTag(ItemTags.BOW_ENCHANTABLE)
                .addOptionalTag(ItemTags.CROSSBOW_ENCHANTABLE)
                .addOptionalTag(ItemTags.TRIDENT_ENCHANTABLE)
                .addOptionalTag(ItemTags.ARMOR_ENCHANTABLE);

        tag(ItemTags.HEAD_ARMOR).add(AEItems.ARCANIUM_HELMET.get());
        tag(ItemTags.CHEST_ARMOR).add(AEItems.ARCANIUM_CHESTPLATE.get());
        tag(ItemTags.LEG_ARMOR).add(AEItems.ARCANIUM_LEGGINGS.get());
        tag(ItemTags.FOOT_ARMOR).add(AEItems.ARCANIUM_BOOTS.get());

        tag(ItemTags.SWORDS).add(AEItems.ARCANIUM_SWORD.get());
        tag(ItemTags.PICKAXES).add(AEItems.ARCANIUM_PICKAXE.get());
        tag(ItemTags.AXES).add(AEItems.ARCANIUM_AXE.get());
        tag(ItemTags.SHOVELS).add(AEItems.ARCANIUM_SHOVEL.get());
        tag(ItemTags.HOES).add(AEItems.ARCANIUM_HOE.get());
        tag(ItemTags.CLUSTER_MAX_HARVESTABLES).add(AEItems.ARCANIUM_PICKAXE.get());
        tag(Tags.Items.MELEE_WEAPON_TOOLS).add(AEItems.ARCANIUM_SWORD.get(), AEItems.ARCANIUM_AXE.get());
        tag(Tags.Items.MINING_TOOL_TOOLS).add(AEItems.ARCANIUM_PICKAXE.get());
    }
}
