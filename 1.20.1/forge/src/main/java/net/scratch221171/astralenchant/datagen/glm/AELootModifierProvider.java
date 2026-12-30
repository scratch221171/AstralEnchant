package net.scratch221171.astralenchant.datagen.glm;

import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.LootTableIdCondition;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.init.AELootTables;
import net.scratch221171.astralenchant.common.loot.MysticRemnantsLootModifier;

public class AELootModifierProvider extends GlobalLootModifierProvider {
    private static final float CHANCE_PER_LEVEL = 0.05F;

    public AELootModifierProvider(PackOutput output) {
        super(output, Constants.MODID);
    }

    @Override
    protected void start() {
        addMysticRemnantsDrop(ID.ENTITIES_NETHER_WART, EntityType.WITCH, AELootTables.NETHER_WART);
        addMysticRemnantsDrop(ID.ENTITIES_WITHER_SKELETON_SKULL, EntityType.WITHER, AELootTables.WITHER_SKELETON_SKULL);
        addMysticRemnantsDrop(ID.ENTITIES_ECHO_SHARD, EntityType.WARDEN, AELootTables.ECHO_SHARD);
        // 1.21ではボグドが落とすが、1.20.1にはいない
        addMaterialDrop(ID.ENTITIES_ROTTEN_BONE, EntityType.STRAY, AELootTables.ROTTEN_BONE);
        addMaterialDrop(ID.ENTITIES_ALLAY_WING, EntityType.ALLAY, AELootTables.ALLAY_WING);
        addMaterialDrop(ID.ENTITIES_VEX_WING, EntityType.VEX, AELootTables.VEX_WING);
        addMaterialDrop(ID.ENTITIES_ENDER_HAND, EntityType.ENDERMAN, AELootTables.ENDER_HAND);
    }

    private void addMaterialDrop(String name, EntityType<?> type, ResourceLocation table) {
        addDrop(name, type, table, CHANCE_PER_LEVEL);
    }

    private void addMysticRemnantsDrop(String name, EntityType<?> type, ResourceLocation table) {
        addDrop(name, type, table, 0F);
    }

    private void addDrop(String name, EntityType<?> type, ResourceLocation table, float chanceWhenDisabled) {
        var isTarget = LootItemEntityPropertyCondition.hasProperties(
                        LootContext.EntityTarget.THIS,
                        EntityPredicate.Builder.entity().of(type))
                .build();
        add(
                name,
                new MysticRemnantsLootModifier(
                        new LootItemCondition[] {isTarget, isOwnTableOf(type)},
                        table,
                        CHANCE_PER_LEVEL,
                        chanceWhenDisabled));
    }

    /** 同じモブに別の表を追加で引くmod(Corail Tombstoneなど)があり、そのたびに抽選すると落ちすぎる */
    private static LootItemCondition isOwnTableOf(EntityType<?> type) {
        return LootTableIdCondition.builder(type.getDefaultLootTable()).build();
    }
}
