package net.scratch221171.astralenchant.datagen.glm;

import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.criterion.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.condition.ConfigCondition;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AELootTables;
import net.scratch221171.astralenchant.config.ConfigID;

public class AELootModifierProvider extends GlobalLootModifierProvider {
    private static final float CHANCE_PER_LEVEL = 0.05F;

    public AELootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MODID);
    }

    @Override
    protected void start() {
        addMysticRemnantsDrop(ID.ENTITIES_NETHER_WART, EntityType.WITCH, AELootTables.NETHER_WART);
        addMysticRemnantsDrop(ID.ENTITIES_WITHER_SKELETON_SKULL, EntityType.WITHER, AELootTables.WITHER_SKELETON_SKULL);
        addMysticRemnantsDrop(ID.ENTITIES_ECHO_SHARD, EntityType.WARDEN, AELootTables.ECHO_SHARD);
        addMaterialDrop(ID.ENTITIES_ROTTEN_BONE, EntityType.BOGGED, AELootTables.ROTTEN_BONE);
        addMaterialDrop(ID.ENTITIES_ALLAY_WING, EntityType.ALLAY, AELootTables.ALLAY_WING);
        addMaterialDrop(ID.ENTITIES_VEX_WING, EntityType.VEX, AELootTables.VEX_WING);
        addMaterialDrop(ID.ENTITIES_ENDER_HAND, EntityType.ENDERMAN, AELootTables.ENDER_HAND);
    }

    private void addMaterialDrop(String name, EntityType<?> type, ResourceKey<LootTable> table) {
        addMysticRemnantsDrop(name, type, table);
        var conditions = new LootItemCondition[] {
            is(type),
            isOwnTableOf(type),
            LootItemKilledByPlayerCondition.killedByPlayer().build(),
            LootItemRandomChanceCondition.randomChance(CHANCE_PER_LEVEL).build()
        };
        add(
                name + "_without_mystic_remnants",
                new AddTableLootModifier(conditions, IGlobalLootModifier.DEFAULT_PRIORITY, table),
                new NotCondition(new ConfigCondition(ConfigID.MYSTIC_REMNANTS)));
    }

    private void addMysticRemnantsDrop(String name, EntityType<?> type, ResourceKey<LootTable> table) {
        var enchantment = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(AEEnchantments.MYSTIC_REMNANTS);
        var chance = new LootItemRandomChanceWithEnchantedBonusCondition(
                0.0F, LevelBasedValue.perLevel(CHANCE_PER_LEVEL), enchantment);
        add(
                name,
                new AddTableLootModifier(
                        new LootItemCondition[] {is(type), isOwnTableOf(type), chance},
                        IGlobalLootModifier.DEFAULT_PRIORITY,
                        table),
                new ConfigCondition(ConfigID.MYSTIC_REMNANTS));
    }

    private LootItemCondition is(EntityType<?> type) {
        return LootItemEntityPropertyCondition.hasProperties(
                        LootContext.EntityTarget.THIS,
                        EntityPredicate.Builder.entity().of(registries.lookupOrThrow(Registries.ENTITY_TYPE), type))
                .build();
    }

    /** 同じモブに別の表を追加で引くmod(Corail Tombstoneなど)があり、そのたびに抽選すると落ちすぎる */
    private static LootItemCondition isOwnTableOf(EntityType<?> type) {
        return LootTableIdCondition.builder(
                        type.getDefaultLootTable().orElseThrow().identifier())
                .build();
    }
}
