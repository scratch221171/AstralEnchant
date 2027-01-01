package net.scratch221171.astralenchant.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.scratch221171.astralenchant.ModUtils;

public final class AETags {
    private static final String COMMON = "c";

    private static ResourceLocation commonId(String path) {
        return ResourceLocation.fromNamespaceAndPath(COMMON, path);
    }

    public static final class Blocks {
        public static final TagKey<Block> STORAGE_BLOCKS_ARCANIUM = createBlock(commonId("storage_blocks/arcanium"));
        public static final TagKey<Block> FEATHER_TOUCH_IGNORED = createBlock(ModUtils.loc("feather_touch_ignored"));
    }

    public static final class Items {
        public static final TagKey<Item> GEMS_ARCANE_QUARTZ = createItem(commonId("gems/arcane_quartz"));
        /** ネザークォーツのほか、AE2のケルタスクォーツなども含む */
        public static final TagKey<Item> QUARTZES = createItem(ModUtils.loc("quartzes"));

        public static final TagKey<Item> GEMS_CERTUS_QUARTZ = createItem(commonId("gems/certus_quartz"));
        public static final TagKey<Item> GEMS_LUMINITE = createItem(commonId("gems/luminite"));
        public static final TagKey<Item> DUSTS_ARCANE_QUARTZ = createItem(commonId("dusts/arcane_quartz"));
        public static final TagKey<Item> TINY_DUSTS = createItem(commonId("tiny_dusts"));
        public static final TagKey<Item> TINY_DUSTS_ARCANE_QUARTZ = createItem(commonId("tiny_dusts/arcane_quartz"));
        public static final TagKey<Item> INGOTS_ARCANIUM = createItem(commonId("ingots/arcanium"));
        public static final TagKey<Item> STORAGE_BLOCKS_ARCANIUM = createItem(commonId("storage_blocks/arcanium"));

        public static final TagKey<Item> TOOLS_WRENCH = createItem(commonId("tools/wrench"));
        public static final TagKey<Item> WRENCHES = createItem(commonId("wrenches"));
        public static final TagKey<Item> MEKANISM_CONFIGURATORS =
                createItem(ResourceLocation.fromNamespaceAndPath("mekanism", "configurators"));
        public static final TagKey<Item> IMMERSIVE_ENGINEERING_HAMMERS =
                createItem(ResourceLocation.fromNamespaceAndPath("immersiveengineering", "tools/hammers"));

        /** 他のmodのレンチとして登録されているアイテム。整備を付けたツールは含まれない */
        public static final TagKey<Item> KNOWN_WRENCHES = createItem(ModUtils.loc("wrenches"));

        public static final TagKey<Item> ELECTRIFICATION_ENCHANTABLE =
                createItem(ModUtils.loc("enchantable/electrification"));
    }

    public static final class Entities {
        /** 手に持った武器による攻撃として扱う飛び道具 */
        public static final TagKey<EntityType<?>> WEAPON_PROJECTILES =
                TagKey.create(Registries.ENTITY_TYPE, ModUtils.loc("weapon_projectiles"));
    }

    private static TagKey<Block> createBlock(final ResourceLocation name) {
        return TagKey.create(Registries.BLOCK, name);
    }

    private static TagKey<Item> createItem(final ResourceLocation name) {
        return TagKey.create(Registries.ITEM, name);
    }
}
