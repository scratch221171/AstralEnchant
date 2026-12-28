package net.scratch221171.astralenchant.datagen.glm;

import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.init.AELootTables;
import net.scratch221171.astralenchant.common.loot.MysticRemnantsLootModifier;

public class AELootModifierProvider extends GlobalLootModifierProvider {
    public AELootModifierProvider(PackOutput output) {
        super(output, Constants.MODID);
    }

    @Override
    protected void start() {
        addMysticRemnantsDrop(ID.ENTITIES_NETHER_WART, EntityType.WITCH, AELootTables.NETHER_WART);
        addMysticRemnantsDrop(ID.ENTITIES_WITHER_SKELETON_SKULL, EntityType.WITHER, AELootTables.WITHER_SKELETON_SKULL);
        addMysticRemnantsDrop(ID.ENTITIES_ECHO_SHARD, EntityType.WARDEN, AELootTables.ECHO_SHARD);
        // 1.21ではボグドが落とす。1.20.1にはいないので、同じくスケルトンの亜種であるストレイで代用する
        addMysticRemnantsDrop(ID.ENTITIES_ROTTEN_BONE, EntityType.STRAY, AELootTables.ROTTEN_BONE);
        addMysticRemnantsDrop(ID.ENTITIES_ALLAY_WING, EntityType.ALLAY, AELootTables.ALLAY_WING);
        addMysticRemnantsDrop(ID.ENTITIES_VEX_WING, EntityType.VEX, AELootTables.VEX_WING);
    }

    private void addMysticRemnantsDrop(String name, EntityType<?> type, ResourceLocation table) {
        var isTarget = LootItemEntityPropertyCondition.hasProperties(
                        LootContext.EntityTarget.THIS,
                        EntityPredicate.Builder.entity().of(type))
                .build();
        add(name, new MysticRemnantsLootModifier(new LootItemCondition[] {isTarget}, table, 0.05F));
    }
}
