package net.scratch221171.astralenchant.datagen.entity;

import java.util.function.BiConsumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.BinomialDistributionGenerator;
import net.scratch221171.astralenchant.common.init.AELootTables;
import net.scratch221171.astralenchant.common.registry.AEItems;

public class AEEntityLootTableProvider implements LootTableSubProvider {

    protected final HolderLookup.Provider provider;

    public AEEntityLootTableProvider(HolderLookup.Provider provider) {
        this.provider = provider;
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        // エンチャントの条件をここに書くと、設定で神秘の残滓を無効にしたときに読み込みエラーになる
        output.accept(
                AELootTables.NETHER_WART,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(BinomialDistributionGenerator.binomial(4, 0.5F))
                                .add(LootItem.lootTableItem(Items.NETHER_WART))));
        output.accept(
                AELootTables.WITHER_SKELETON_SKULL,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(BinomialDistributionGenerator.binomial(2, 0.2F))
                                .add(LootItem.lootTableItem(Items.WITHER_SKELETON_SKULL))));
        output.accept(
                AELootTables.ECHO_SHARD,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(BinomialDistributionGenerator.binomial(2, 0.5F))
                                .add(LootItem.lootTableItem(Items.ECHO_SHARD))));
        output.accept(
                AELootTables.ROTTEN_BONE,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(BinomialDistributionGenerator.binomial(3, 0.3F))
                                .add(LootItem.lootTableItem(AEItems.ROTTEN_BONE.get()))));
        output.accept(
                AELootTables.ALLAY_WING,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(BinomialDistributionGenerator.binomial(2, 0.5F))
                                .add(LootItem.lootTableItem(AEItems.ALLAY_WING.get()))));
        output.accept(
                AELootTables.VEX_WING,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(BinomialDistributionGenerator.binomial(2, 0.5F))
                                .add(LootItem.lootTableItem(AEItems.VEX_WING.get()))));
        output.accept(
                AELootTables.ENDER_HAND,
                LootTable.lootTable()
                        .withPool(LootPool.lootPool()
                                .setRolls(BinomialDistributionGenerator.binomial(2, 0.5F))
                                .add(LootItem.lootTableItem(AEItems.ENDER_HAND.get()))));
    }
}
