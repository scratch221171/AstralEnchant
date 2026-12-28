package net.scratch221171.astralenchant.datagen.glm;

import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.critereon.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.condition.ConfigCondition;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AELootTables;
import net.scratch221171.astralenchant.config.ConfigID;

public class AELootModifierProvider extends GlobalLootModifierProvider {
    public AELootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Constants.MODID);
    }

    @Override
    protected void start() {
        addMysticRemnantsDrop(ID.ENTITIES_NETHER_WART, EntityType.WITCH, AELootTables.NETHER_WART);
        addMysticRemnantsDrop(ID.ENTITIES_WITHER_SKELETON_SKULL, EntityType.WITHER, AELootTables.WITHER_SKELETON_SKULL);
        addMysticRemnantsDrop(ID.ENTITIES_ECHO_SHARD, EntityType.WARDEN, AELootTables.ECHO_SHARD);
        addMysticRemnantsDrop(ID.ENTITIES_ROTTEN_BONE, EntityType.BOGGED, AELootTables.ROTTEN_BONE);
        addMysticRemnantsDrop(ID.ENTITIES_ALLAY_WING, EntityType.ALLAY, AELootTables.ALLAY_WING);
        addMysticRemnantsDrop(ID.ENTITIES_VEX_WING, EntityType.VEX, AELootTables.VEX_WING);
    }

    private void addMysticRemnantsDrop(String name, EntityType<?> type, ResourceKey<LootTable> table) {
        var enchantment = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(AEEnchantments.MYSTIC_REMNANTS);
        var chance =
                new LootItemRandomChanceWithEnchantedBonusCondition(0.0F, LevelBasedValue.perLevel(0.05F), enchantment);
        add(
                name,
                new AddTableLootModifier(new LootItemCondition[] {is(type), chance}, table),
                new ConfigCondition(ConfigID.MYSTIC_REMNANTS));
    }

    private static LootItemCondition is(EntityType<?> type) {
        return LootItemEntityPropertyCondition.hasProperties(
                        LootContext.EntityTarget.THIS,
                        EntityPredicate.Builder.entity().of(type))
                .build();
    }

    private static LootItemCondition is(TagKey<EntityType<?>> tag) {
        return LootItemEntityPropertyCondition.hasProperties(
                        LootContext.EntityTarget.THIS,
                        EntityPredicate.Builder.entity().of(tag))
                .build();
    }
}
