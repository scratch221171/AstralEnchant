package net.scratch221171.astralenchant.datagen.tag;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import org.jspecify.annotations.NonNull;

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

    // 設置した後にアイテムの専用の値も読み込んで、エネルギーを上書きしたり液体を足したりするので、その値を付けて落とす普段の壊れ方に任せる
    private static final List<String> READ_FROM_ITEM =
            List.of("evilcraft:entangled_chalice", "ironfurnaces:heater", "stellaris:power_bank_t1");

    // 本体は別のブロックなのに、部品にもアイテムがあって見分けられず、本体を残して部品だけが取れてしまう
    private static final List<String> MACHINE_PARTS = List.of(
            "witchery:altar_component",
            "witchery:cauldron_component",
            "witchery:component",
            "witchery:distillery_component",
            "witchery:iron_witches_oven_fume_extension_component");

    public AEBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Constants.MODID);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider lookupProvider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(AEBlocks.ARCANIUM_BLOCK.get())
                .add(AEBlocks.ENCHANTERS_WORKBENCH.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(AEBlocks.ARCANIUM_BLOCK.get());
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(AEBlocks.ENCHANTERS_WORKBENCH.get());

        tag(AETags.Blocks.STORAGE_BLOCKS_ARCANIUM).add(AEBlocks.ARCANIUM_BLOCK.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).addTag(AETags.Blocks.STORAGE_BLOCKS_ARCANIUM);

        var ignored = getOrCreateRawBuilder(AETags.Blocks.FEATHER_TOUCH_IGNORED);
        FEATHER_TOUCH_IGNORED.forEach(id -> ignored.addOptionalElement(Identifier.parse(id)));
        READ_FROM_ITEM.forEach(id -> ignored.addOptionalElement(Identifier.parse(id)));
        MACHINE_PARTS.forEach(id -> ignored.addOptionalElement(Identifier.parse(id)));
    }
}
