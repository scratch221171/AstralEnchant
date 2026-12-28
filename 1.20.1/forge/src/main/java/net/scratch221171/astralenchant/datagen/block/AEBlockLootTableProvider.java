package net.scratch221171.astralenchant.datagen.block;

import java.util.Set;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import org.jetbrains.annotations.NotNull;

public class AEBlockLootTableProvider extends BlockLootSubProvider {
    public AEBlockLootTableProvider() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        dropSelf(AEBlocks.ARCANIUM_BLOCK.get());
        dropSelf(AEBlocks.ENCHANTERS_WORKBENCH.get());
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return AEBlocks.REGISTER.getEntries().stream()
                .map(RegistryObject::get)
                .map(block -> (Block) block)
                .toList();
    }
}
