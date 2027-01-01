package net.scratch221171.astralenchant.datagen.recipe;

import appeng.recipes.handlers.InscriberRecipeBuilder;
import appeng.recipes.transform.TransformCircumstance;
import appeng.recipes.transform.TransformRecipeBuilder;
import java.util.List;
import java.util.function.Consumer;
import mekanism.api.datagen.recipe.builder.ItemStackToItemStackRecipeBuilder;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.common.crafting.conditions.NotCondition;
import net.minecraftforge.common.crafting.conditions.TagEmptyCondition;
import net.minecraftforge.registries.ForgeRegistries;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.component.AEItemData;
import net.scratch221171.astralenchant.common.condition.ConfigCondition;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AEEnchantmentRegistry;
import net.scratch221171.astralenchant.common.registry.AEItems;
import net.scratch221171.astralenchant.common.registry.AERecipeSerializers;
import net.scratch221171.astralenchant.config.ConfigID;
import org.jetbrains.annotations.NotNull;

public class AERecipeProvider extends RecipeProvider {
    public AERecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> output) {
        {
            SimpleCookingRecipeBuilder.smelting(
                            Ingredient.of(Items.ENCHANTED_BOOK),
                            RecipeCategory.MISC,
                            AEItems.ENCHANTMENT_SHARD.get(),
                            0.0f,
                            400)
                    .unlockedBy("has_enchanted_book", has(Items.ENCHANTED_BOOK))
                    .save(output, ModUtils.loc(ID.ENCHANTMENT_SHARD + "_smelting"));

            SimpleCookingRecipeBuilder.blasting(
                            Ingredient.of(Items.ENCHANTED_BOOK),
                            RecipeCategory.MISC,
                            AEItems.ENCHANTMENT_SHARD.get(),
                            0.0f,
                            200)
                    .unlockedBy("has_enchanted_book", has(Items.ENCHANTED_BOOK))
                    .save(output, ModUtils.loc(ID.ENCHANTMENT_SHARD + "_blasting"));
        }

        {
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.ARCANE_QUARTZ.get(), 2)
                    .requires(AEItems.ENCHANTMENT_SHARD.get())
                    .requires(Items.QUARTZ)
                    .requires(Items.AMETHYST_SHARD)
                    .unlockedBy(getHasName(AEItems.ENCHANTMENT_SHARD.get()), has(AEItems.ENCHANTMENT_SHARD.get()))
                    .save(output);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.ENCHANTERS_GUIDE.get())
                    .requires(Items.BOOK)
                    .requires(AEItems.ENCHANTMENT_SHARD.get())
                    .unlockedBy(getHasName(AEItems.ENCHANTMENT_SHARD.get()), has(AEItems.ENCHANTMENT_SHARD.get()))
                    .save(output);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.LAVAPROOF_ARCANE_QUARTZ.get(), 4)
                    .requires(Items.MAGMA_CREAM)
                    .requires(AETags.Items.GEMS_ARCANE_QUARTZ)
                    .requires(AETags.Items.GEMS_ARCANE_QUARTZ)
                    .requires(AETags.Items.GEMS_ARCANE_QUARTZ)
                    .requires(AETags.Items.GEMS_ARCANE_QUARTZ)
                    .unlockedBy(getHasName(AEItems.ARCANE_QUARTZ.get()), has(AEItems.ARCANE_QUARTZ.get()))
                    .save(output);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.LUMINITE.get(), 4)
                    .requires(Items.LAVA_BUCKET)
                    .requires(AEItems.LAVAPROOF_ARCANE_QUARTZ.get())
                    .requires(AEItems.LAVAPROOF_ARCANE_QUARTZ.get())
                    .requires(AEItems.LAVAPROOF_ARCANE_QUARTZ.get())
                    .requires(AEItems.LAVAPROOF_ARCANE_QUARTZ.get())
                    .unlockedBy(
                            getHasName(AEItems.LAVAPROOF_ARCANE_QUARTZ.get()),
                            has(AEItems.LAVAPROOF_ARCANE_QUARTZ.get()))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AEItems.RESONANT_ARCANE_QUARTZ.get())
                    .pattern("111")
                    .pattern("121")
                    .pattern("111")
                    .define('1', Items.SCULK)
                    .define('2', AEItems.GROWN_ARCANE_QUARTZ.get())
                    .unlockedBy(getHasName(AEItems.GROWN_ARCANE_QUARTZ.get()), has(AEItems.GROWN_ARCANE_QUARTZ.get()))
                    .save(output);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.ARCANE_QUARTZ_DUST.get())
                    .requires(AEItems.ARCANE_QUARTZ_TINY_DUST.get())
                    .requires(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ)
                    .requires(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ)
                    .requires(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ)
                    .requires(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ)
                    .requires(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ)
                    .requires(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ)
                    .requires(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ)
                    .requires(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ)
                    .unlockedBy(
                            getHasName(AEItems.ARCANE_QUARTZ_TINY_DUST.get()),
                            has(AEItems.ARCANE_QUARTZ_TINY_DUST.get()))
                    .save(output);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.ARCANE_QUARTZ_TINY_DUST.get(), 9)
                    .requires(AETags.Items.DUSTS_ARCANE_QUARTZ)
                    .unlockedBy(getHasName(AEItems.ARCANE_QUARTZ_DUST.get()), has(AEItems.ARCANE_QUARTZ_DUST.get()))
                    .save(output);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.ARCANIUM_INGOT.get())
                    .requires(Items.IRON_INGOT)
                    .requires(Items.AMETHYST_SHARD)
                    .requires(Items.GOLD_NUGGET)
                    .requires(AETags.Items.TINY_DUSTS_ARCANE_QUARTZ)
                    .unlockedBy(
                            getHasName(AEItems.ARCANE_QUARTZ_TINY_DUST.get()),
                            has(AEItems.ARCANE_QUARTZ_TINY_DUST.get()))
                    .save(output, ModUtils.loc(ID.ARCANIUM_INGOT + "_from_" + ID.ARCANE_QUARTZ));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AEBlocks.ARCANIUM_BLOCK.get())
                    .pattern("111")
                    .pattern("121")
                    .pattern("111")
                    .define('1', AETags.Items.INGOTS_ARCANIUM)
                    .define('2', AEItems.ARCANIUM_INGOT.get())
                    .unlockedBy(getHasName(AEItems.ARCANIUM_INGOT.get()), has(AETags.Items.INGOTS_ARCANIUM))
                    .save(output, ModUtils.loc(ID.ARCANIUM_BLOCK + "_from_" + ID.ARCANIUM_INGOT));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.ARCANIUM_INGOT.get(), 9)
                    .requires(AETags.Items.STORAGE_BLOCKS_ARCANIUM)
                    .unlockedBy(getHasName(AEBlocks.ARCANIUM_BLOCK.get()), has(AETags.Items.STORAGE_BLOCKS_ARCANIUM))
                    .save(output, ModUtils.loc(ID.ARCANIUM_INGOT + "_from_" + ID.ARCANIUM_BLOCK));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AEItems.BUDDING_ARCANIUM_INGOT.get(), 4)
                    .pattern("324")
                    .pattern("212")
                    .pattern("423")
                    .define('1', Items.BUDDING_AMETHYST)
                    .define('2', AETags.Items.INGOTS_ARCANIUM)
                    .define('3', AETags.Items.GEMS_ARCANE_QUARTZ)
                    .define('4', Items.AMETHYST_SHARD)
                    .unlockedBy(getHasName(Items.BUDDING_AMETHYST), has(Items.BUDDING_AMETHYST))
                    .save(withResultTag(output, AEItemData.processingProgressTag(0f)));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.ENCHANTMENT_VESSEL.get())
                    .requires(Items.BOOK)
                    .requires(AETags.Items.DUSTS_ARCANE_QUARTZ)
                    .requires(Items.SOUL_SAND)
                    .requires(Items.GHAST_TEAR)
                    .requires(Items.INK_SAC)
                    .unlockedBy(getHasName(Items.BOOK), has(Items.BOOK))
                    .save(output);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.RESONANT_VESSEL.get())
                    .requires(AEItems.ENCHANTMENT_VESSEL.get())
                    .requires(AEItems.RESONANT_ARCANE_QUARTZ.get())
                    .requires(Items.REINFORCED_DEEPSLATE)
                    .requires(Items.PHANTOM_MEMBRANE)
                    .requires(Items.GLOW_INK_SAC)
                    .unlockedBy(getHasName(AEItems.ENCHANTMENT_VESSEL.get()), has(AEItems.ENCHANTMENT_VESSEL.get()))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, AEItems.ARCANIUM_HELMET.get())
                    .pattern("111")
                    .pattern("121")
                    .define('1', AETags.Items.INGOTS_ARCANIUM)
                    .define('2', Items.EMERALD)
                    .unlockedBy(getHasName(AEItems.ARCANIUM_INGOT.get()), has(AETags.Items.INGOTS_ARCANIUM))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, AEItems.ARCANIUM_CHESTPLATE.get())
                    .pattern("1 1")
                    .pattern("111")
                    .pattern("121")
                    .define('1', AETags.Items.INGOTS_ARCANIUM)
                    .define('2', Items.DIAMOND)
                    .unlockedBy(getHasName(AEItems.ARCANIUM_INGOT.get()), has(AETags.Items.INGOTS_ARCANIUM))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, AEItems.ARCANIUM_LEGGINGS.get())
                    .pattern("111")
                    .pattern("2 2")
                    .pattern("1 1")
                    .define('1', AETags.Items.INGOTS_ARCANIUM)
                    .define('2', Items.AMETHYST_SHARD)
                    .unlockedBy(getHasName(AEItems.ARCANIUM_INGOT.get()), has(AETags.Items.INGOTS_ARCANIUM))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, AEItems.ARCANIUM_BOOTS.get())
                    .pattern("1 1")
                    .pattern("2 2")
                    .define('1', AETags.Items.INGOTS_ARCANIUM)
                    .define('2', Items.QUARTZ)
                    .unlockedBy(getHasName(AEItems.ARCANIUM_INGOT.get()), has(AETags.Items.INGOTS_ARCANIUM))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, AEItems.ARCANIUM_SWORD.get())
                    .pattern("1")
                    .pattern("1")
                    .pattern("2")
                    .define('1', AETags.Items.INGOTS_ARCANIUM)
                    .define('2', Tags.Items.RODS_WOODEN)
                    .unlockedBy(getHasName(AEItems.ARCANIUM_INGOT.get()), has(AETags.Items.INGOTS_ARCANIUM))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, AEItems.ARCANIUM_PICKAXE.get())
                    .pattern("111")
                    .pattern(" 2 ")
                    .pattern(" 2 ")
                    .define('1', AETags.Items.INGOTS_ARCANIUM)
                    .define('2', Tags.Items.RODS_WOODEN)
                    .unlockedBy(getHasName(AEItems.ARCANIUM_INGOT.get()), has(AETags.Items.INGOTS_ARCANIUM))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, AEItems.ARCANIUM_AXE.get())
                    .pattern("11")
                    .pattern("12")
                    .pattern(" 2")
                    .define('1', AETags.Items.INGOTS_ARCANIUM)
                    .define('2', Tags.Items.RODS_WOODEN)
                    .unlockedBy(getHasName(AEItems.ARCANIUM_INGOT.get()), has(AETags.Items.INGOTS_ARCANIUM))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, AEItems.ARCANIUM_SHOVEL.get())
                    .pattern("1")
                    .pattern("2")
                    .pattern("2")
                    .define('1', AETags.Items.INGOTS_ARCANIUM)
                    .define('2', Tags.Items.RODS_WOODEN)
                    .unlockedBy(getHasName(AEItems.ARCANIUM_INGOT.get()), has(AETags.Items.INGOTS_ARCANIUM))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, AEItems.ARCANIUM_HOE.get())
                    .pattern("11")
                    .pattern(" 2")
                    .pattern(" 2")
                    .define('1', AETags.Items.INGOTS_ARCANIUM)
                    .define('2', Tags.Items.RODS_WOODEN)
                    .unlockedBy(getHasName(AEItems.ARCANIUM_INGOT.get()), has(AETags.Items.INGOTS_ARCANIUM))
                    .save(output);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.FAMILIAR_SPAWN_EGG.get())
                    .requires(AEItems.VEX_WING.get())
                    .requires(Tags.Items.EGGS)
                    .requires(Items.IRON_SWORD)
                    .requires(Tags.Items.DYES_LIGHT_BLUE)
                    .unlockedBy(getHasName(AEItems.VEX_WING.get()), has(AEItems.VEX_WING.get()))
                    .save(output);

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AEItems.GLIMMERING_SEALING_WAX.get())
                    .requires(Items.HONEYCOMB)
                    .requires(AEItems.ENCHANTMENT_SHARD.get())
                    .unlockedBy(getHasName(AEItems.ENCHANTMENT_SHARD.get()), has(AEItems.ENCHANTMENT_SHARD.get()))
                    .save(output);

            SpecialRecipeBuilder.special(AERecipeSerializers.SEALING_WAX.get())
                    .save(
                            output,
                            ModUtils.loc(ID.GLIMMERING_SEALING_WAX + "_toggling")
                                    .toString());

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AEBlocks.ENCHANTERS_WORKBENCH.get())
                    .pattern("121")
                    .pattern("343")
                    .pattern("555")
                    .define('1', AETags.Items.GEMS_LUMINITE)
                    .define('2', Items.PURPLE_CARPET)
                    .define('3', Tags.Items.OBSIDIAN)
                    .define('4', Items.ENCHANTING_TABLE)
                    .define('5', Tags.Items.BOOKSHELVES)
                    .unlockedBy(getHasName(AEItems.LUMINITE.get()), has(AEItems.LUMINITE.get()))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, Items.REINFORCED_DEEPSLATE)
                    .pattern("121")
                    .pattern("232")
                    .pattern("121")
                    .define('1', AEItems.ROTTEN_BONE.get())
                    .define('2', Items.DEEPSLATE)
                    .define('3', Items.POLISHED_BASALT)
                    .unlockedBy(getHasName(AEItems.ROTTEN_BONE.get()), has(AEItems.ROTTEN_BONE.get()))
                    .save(output, ModUtils.loc(getPath(Items.REINFORCED_DEEPSLATE)));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.BUDDING_AMETHYST)
                    .pattern("123")
                    .pattern("242")
                    .pattern("321")
                    .define('1', Items.AMETHYST_SHARD)
                    .define('2', Blocks.AMETHYST_BLOCK)
                    .define('3', AEItems.ARCANE_QUARTZ.get())
                    .define('4', AEItems.ALLAY_WING.get())
                    .unlockedBy(getHasName(AEItems.ALLAY_WING.get()), has(AEItems.ALLAY_WING.get()))
                    .save(output, ModUtils.loc(getPath(Items.BUDDING_AMETHYST)));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.END_PORTAL_FRAME)
                    .pattern("141")
                    .pattern("232")
                    .pattern("222")
                    .define('1', Items.GREEN_DYE)
                    .define('2', Items.END_STONE_BRICKS)
                    .define('3', AEItems.ENDER_HAND.get())
                    .define('4', Items.HOPPER)
                    .unlockedBy(getHasName(AEItems.ENDER_HAND.get()), has(AEItems.ENDER_HAND.get()))
                    .save(output, ModUtils.loc(getPath(Items.END_PORTAL_FRAME)));

            ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, Items.MYCELIUM, 8)
                    .pattern("111")
                    .pattern("121")
                    .pattern("111")
                    .define('1', Items.DIRT)
                    .define('2', AEItems.ROTTEN_BONE.get())
                    .unlockedBy(getHasName(AEItems.ROTTEN_BONE.get()), has(AEItems.ROTTEN_BONE.get()))
                    .save(output, ModUtils.loc(getPath(Items.MYCELIUM)));

            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, Items.SCULK_SENSOR)
                    .pattern("131")
                    .pattern("222")
                    .define('1', AEItems.ALLAY_WING.get())
                    .define('2', Items.SCULK)
                    .define('3', Items.REDSTONE)
                    .unlockedBy(getHasName(AEItems.ALLAY_WING.get()), has(AEItems.ALLAY_WING.get()))
                    .save(output, ModUtils.loc(getPath(Items.SCULK_SENSOR)));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, Items.LIGHT, 16)
                    .requires(AETags.Items.GEMS_LUMINITE)
                    .requires(Tags.Items.DUSTS_GLOWSTONE)
                    .requires(Tags.Items.DUSTS_GLOWSTONE)
                    .unlockedBy(getHasName(AEItems.LUMINITE.get()), has(AEItems.LUMINITE.get()))
                    .save(output, ModUtils.loc(getPath(Items.LIGHT)));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 3)
                    .requires(AEItems.ROTTEN_BONE.get())
                    .unlockedBy(getHasName(AEItems.ROTTEN_BONE.get()), has(AEItems.ROTTEN_BONE.get()))
                    .save(output, ModUtils.loc(getPath(Items.BONE_MEAL) + "_from_" + ID.ROTTEN_BONE));

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AEItems.ENCHANTMENT_SEEDS.get(), 8)
                    .pattern("111")
                    .pattern("121")
                    .pattern("111")
                    .define('1', Tags.Items.SEEDS)
                    .define('2', AEItems.ENCHANTMENT_SHARD.get())
                    .unlockedBy(getHasName(AEItems.ENCHANTMENT_SHARD.get()), has(AEItems.ENCHANTMENT_SHARD.get()))
                    .save(output);

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.VEX_ARMOR_TRIM_SMITHING_TEMPLATE, 2)
                    .pattern("121")
                    .pattern("131")
                    .pattern("111")
                    .define('1', Items.DIAMOND)
                    .define('2', AEItems.VEX_WING.get())
                    .define('3', Items.COBBLESTONE)
                    .unlockedBy(getHasName(AEItems.VEX_WING.get()), has(AEItems.VEX_WING.get()))
                    .save(
                            output,
                            ModUtils.loc(getPath(Items.VEX_ARMOR_TRIM_SMITHING_TEMPLATE) + "_from_" + ID.VEX_WING));
        }

        {
            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.NULLIFICATION)),
                    AEEnchantments.NULLIFICATION,
                    builder -> {
                        var sharpness = Enchantments.SHARPNESS;
                        var smite = Enchantments.SMITE;
                        var bane_of_arthropods = Enchantments.BANE_OF_ARTHROPODS;
                        var power = Enchantments.POWER_ARROWS;
                        var piercing = Enchantments.PIERCING;
                        var sweeping_edge = Enchantments.SWEEPING_EDGE;
                        var impaling = Enchantments.IMPALING;
                        builder.unlockedBy(
                                        getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                                .pattern("123")
                                .pattern("456")
                                .pattern("789")
                                .define('1', enchantedBook(sharpness, 5))
                                .define('2', enchantedBook(smite, 5))
                                .define('3', enchantedBook(bane_of_arthropods, 5))
                                .define('4', enchantedBook(power, 5))
                                .define('5', Items.END_CRYSTAL)
                                .define('6', enchantedBook(piercing, 4))
                                .define('7', enchantedBook(sweeping_edge, 3))
                                .define('8', AEItems.RESONANT_VESSEL.get())
                                .define('9', enchantedBook(impaling, 5));
                    });

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.LAST_STAND)),
                    AEEnchantments.LAST_STAND,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                            .pattern("123")
                            .pattern("242")
                            .pattern("565")
                            .define('1', potion(Potions.STRONG_REGENERATION))
                            .define('2', Items.EXPERIENCE_BOTTLE)
                            .define('3', potion(Potions.LONG_FIRE_RESISTANCE))
                            .define('4', Items.TOTEM_OF_UNDYING)
                            .define('5', Items.ENDER_EYE)
                            .define('6', AEItems.RESONANT_VESSEL.get()));

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.ESSENCE_OF_ENCHANTMENT)),
                    AEEnchantments.ESSENCE_OF_ENCHANTMENT,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                            .pattern("111")
                            .pattern("121")
                            .pattern("343")
                            .define('1', Items.BOOKSHELF)
                            .define('2', Items.ENCHANTING_TABLE)
                            .define('3', Tags.Items.ENCHANTING_FUELS)
                            .define('4', AEItems.RESONANT_VESSEL.get()));

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.RESILIENCE)),
                    AEEnchantments.RESILIENCE,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.ENCHANTMENT_VESSEL.get()), has(AEItems.ENCHANTMENT_VESSEL.get()))
                            .pattern("121")
                            .pattern("343")
                            .pattern("151")
                            .define('1', Items.PHANTOM_MEMBRANE)
                            .define('2', Items.BLAZE_ROD)
                            .define('3', Tags.Items.ENDER_PEARLS)
                            .define('4', Items.CLOCK)
                            .define('5', AEItems.ENCHANTMENT_VESSEL.get()));

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.FEATHER_TOUCH)),
                    AEEnchantments.FEATHER_TOUCH,
                    builder -> {
                        var silk_touch = Enchantments.SILK_TOUCH;
                        builder.unlockedBy(
                                        getHasName(AEItems.ENCHANTMENT_VESSEL.get()),
                                        has(AEItems.ENCHANTMENT_VESSEL.get()))
                                .pattern("121")
                                .pattern("343")
                                .pattern("565")
                                .define('1', Tags.Items.FEATHERS)
                                .define('2', Items.AMETHYST_BLOCK)
                                .define('3', Items.DEEPSLATE)
                                .define('4', enchantedBook(silk_touch, 1))
                                .define('5', Items.BRUSH)
                                .define('6', AEItems.ENCHANTMENT_VESSEL.get());
                    });

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.AFFINITY)),
                    AEEnchantments.AFFINITY,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                            .pattern("121")
                            .pattern("232")
                            .pattern("141")
                            .define('1', AETags.Items.GEMS_LUMINITE)
                            .define('2', Items.ANVIL)
                            .define('3', Items.HEART_OF_THE_SEA)
                            .define('4', AEItems.RESONANT_VESSEL.get()));

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.ENDLESS_APPETITE)),
                    AEEnchantments.ENDLESS_APPETITE,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                            .pattern("123")
                            .pattern("456")
                            .pattern("789")
                            .define('1', Items.BAKED_POTATO)
                            .define('2', Items.GOLDEN_CARROT)
                            .define('3', Items.GLOW_BERRIES)
                            .define('4', Items.GOLDEN_APPLE)
                            .define('5', Items.GLISTERING_MELON_SLICE)
                            .define('6', Items.ENCHANTED_GOLDEN_APPLE)
                            .define('7', Items.RABBIT_STEW)
                            .define('8', AEItems.RESONANT_VESSEL.get())
                            .define('9', Items.MUSHROOM_STEW));

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.DEXTERITY)),
                    AEEnchantments.DEXTERITY,
                    builder -> {
                        var swift_sneak = Enchantments.SWIFT_SNEAK;
                        builder.unlockedBy(
                                        getHasName(AEItems.ENCHANTMENT_VESSEL.get()),
                                        has(AEItems.ENCHANTMENT_VESSEL.get()))
                                .pattern("121")
                                .pattern("232")
                                .pattern("141")
                                .define('1', Items.SUGAR)
                                .define('2', potion(Potions.STRONG_SWIFTNESS))
                                .define('3', enchantedBook(swift_sneak, 3))
                                .define('4', AEItems.ENCHANTMENT_VESSEL.get());
                    });

            enchantedBookRecipe(
                    // 材料のエンチャントが無効だと作れない
                    withConditions(
                            output,
                            new ConfigCondition(ConfigID.OVERLOAD),
                            new ConfigCondition(ConfigID.AFFINITY),
                            new ConfigCondition(ConfigID.ESSENCE_OF_ENCHANTMENT)),
                    AEEnchantments.OVERLOAD,
                    builder -> {
                        var affinity = AEEnchantmentRegistry.get(AEEnchantments.AFFINITY);
                        var eoe = AEEnchantmentRegistry.get(AEEnchantments.ESSENCE_OF_ENCHANTMENT);
                        builder.unlockedBy(
                                        getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                                .pattern("121")
                                .pattern("343")
                                .pattern("121")
                                .define('1', Tags.Items.NETHER_STARS)
                                .define('2', enchantedBook(affinity, 1))
                                .define('3', enchantedBook(eoe, 1))
                                .define('4', AEItems.RESONANT_VESSEL.get());
                    });

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.EXPANSE), new ModLoadedCondition("curios")),
                    AEEnchantments.EXPANSE,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                            .pattern("123")
                            .pattern("242")
                            .pattern("351")
                            .define('1', Items.CHAIN)
                            .define('2', ItemTags.WOOL)
                            .define('3', Items.PHANTOM_MEMBRANE)
                            .define('4', Tags.Items.CHESTS_ENDER)
                            .define('5', AEItems.RESONANT_VESSEL.get()));

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.REACTIVE_ARMOR)),
                    AEEnchantments.REACTIVE_ARMOR,
                    builder -> {
                        var prot = Enchantments.ALL_DAMAGE_PROTECTION;
                        var projectile_prot = Enchantments.PROJECTILE_PROTECTION;
                        var blast_prot = Enchantments.BLAST_PROTECTION;
                        var fire_prot = Enchantments.FIRE_PROTECTION;
                        builder.unlockedBy(
                                        getHasName(AEItems.ENCHANTMENT_VESSEL.get()),
                                        has(AEItems.ENCHANTMENT_VESSEL.get()))
                                .pattern("123")
                                .pattern("242")
                                .pattern("567")
                                .define('1', enchantedBook(prot, 4))
                                .define('2', potion(Potions.TURTLE_MASTER))
                                .define('3', enchantedBook(projectile_prot, 4))
                                .define('4', Items.TURTLE_HELMET)
                                .define('5', enchantedBook(blast_prot, 4))
                                .define('6', AEItems.ENCHANTMENT_VESSEL.get())
                                .define('7', enchantedBook(fire_prot, 4));
                    });

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.MYSTIC_REMNANTS)),
                    AEEnchantments.MYSTIC_REMNANTS,
                    builder -> {
                        var looting = Enchantments.MOB_LOOTING;
                        builder.unlockedBy(
                                        getHasName(AEItems.ENCHANTMENT_VESSEL.get()),
                                        has(AEItems.ENCHANTMENT_VESSEL.get()))
                                .pattern(" 1 ")
                                .pattern("232")
                                .pattern("141")
                                .define('1', ItemTags.CANDLES)
                                .define('2', Items.SOUL_LANTERN)
                                .define('3', enchantedBook(looting, 3))
                                .define('4', AEItems.ENCHANTMENT_VESSEL.get());
                    });

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.CURSE_OF_IGNORANCE)),
                    AEEnchantments.CURSE_OF_IGNORANCE,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                            .pattern("121")
                            .pattern("232")
                            .pattern("141")
                            .define('1', blackItems())
                            .define('2', Items.INK_SAC)
                            .define('3', Tags.Items.DYES_BLACK)
                            .define('4', AEItems.RESONANT_VESSEL.get()));

            enchantedBookRecipe(
                    withConditions(
                            output,
                            new ConfigCondition(ConfigID.CURSE_OF_ENCHANTMENT),
                            new ConfigCondition(ConfigID.CURSE_OF_IGNORANCE)),
                    AEEnchantments.CURSE_OF_ENCHANTMENT,
                    builder -> {
                        var vanishing = Enchantments.VANISHING_CURSE;
                        var binding = Enchantments.BINDING_CURSE;
                        var ignorance = AEEnchantmentRegistry.get(AEEnchantments.CURSE_OF_IGNORANCE);
                        builder.unlockedBy(
                                        getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                                .pattern("121")
                                .pattern("345")
                                .pattern("161")
                                .define('1', Items.CHAIN)
                                .define('2', enchantedBook(ignorance, 1))
                                .define('3', enchantedBook(vanishing, 1))
                                .define('4', Items.CRYING_OBSIDIAN)
                                .define('5', enchantedBook(binding, 1))
                                .define('6', AEItems.RESONANT_VESSEL.get());
                    });

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.DISTORTION)),
                    AEEnchantments.DISTORTION,
                    builder -> {
                        var sweeping = Enchantments.SWEEPING_EDGE;
                        builder.unlockedBy(
                                        getHasName(AEItems.ENCHANTMENT_VESSEL.get()),
                                        has(AEItems.ENCHANTMENT_VESSEL.get()))
                                .pattern("121")
                                .pattern("232")
                                .pattern("141")
                                .define('1', Tags.Items.TOOLS_FISHING_RODS)
                                .define('2', enchantedBook(sweeping, 3))
                                .define('3', AEItems.ENDER_HAND.get())
                                .define('4', AEItems.ENCHANTMENT_VESSEL.get());
                    });

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.OVER_MENDING)),
                    AEEnchantments.OVER_MENDING,
                    builder -> {
                        var mending = Enchantments.MENDING;
                        builder.unlockedBy(
                                        getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                                .pattern("121")
                                .pattern("343")
                                .pattern("151")
                                .define('1', Items.EXPERIENCE_BOTTLE)
                                .define('2', Tags.Items.GEMS_DIAMOND)
                                .define('3', Items.REINFORCED_DEEPSLATE)
                                .define('4', enchantedBook(mending, 1))
                                .define('5', AEItems.RESONANT_VESSEL.get());
                    });

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.ALMIGHTY)),
                    AEEnchantments.ALMIGHTY,
                    builder -> {
                        var efficiency = Enchantments.BLOCK_EFFICIENCY;
                        builder.unlockedBy(
                                        getHasName(AEItems.ENCHANTMENT_VESSEL.get()),
                                        has(AEItems.ENCHANTMENT_VESSEL.get()))
                                .pattern("123")
                                .pattern("242")
                                .pattern("567")
                                .define('1', ItemTags.PICKAXES)
                                .define('2', enchantedBook(efficiency, 5))
                                .define('3', ItemTags.AXES)
                                .define('4', Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)
                                .define('5', ItemTags.SHOVELS)
                                .define('6', AEItems.ENCHANTMENT_VESSEL.get())
                                .define('7', ItemTags.HOES);
                    });

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.CURSE_OF_INTANGIBILITY)),
                    AEEnchantments.CURSE_OF_INTANGIBILITY,
                    builder -> {
                        var depth_strider = Enchantments.DEPTH_STRIDER;
                        builder.unlockedBy(
                                        getHasName(AEItems.RESONANT_VESSEL.get()), has(AEItems.RESONANT_VESSEL.get()))
                                .pattern("121")
                                .pattern("343")
                                .pattern("151")
                                .define('1', AEItems.VEX_WING.get())
                                .define('2', Items.ENDER_EYE)
                                .define('3', Items.PHANTOM_MEMBRANE)
                                .define('4', enchantedBook(depth_strider, 3))
                                .define('5', AEItems.RESONANT_VESSEL.get());
                    });

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.REPRISAL)),
                    AEEnchantments.REPRISAL,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.ENCHANTMENT_VESSEL.get()), has(AEItems.ENCHANTMENT_VESSEL.get()))
                            .pattern("121")
                            .pattern("343")
                            .pattern("565")
                            .define('1', Items.SLIME_BLOCK)
                            .define('2', Items.TARGET)
                            .define('3', Items.STICKY_PISTON)
                            .define('4', Items.REPEATER)
                            .define('5', Tags.Items.TOOLS_CROSSBOWS)
                            .define('6', AEItems.ENCHANTMENT_VESSEL.get()));

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.RENOWN)),
                    AEEnchantments.RENOWN,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.ENCHANTMENT_VESSEL.get()), has(AEItems.ENCHANTMENT_VESSEL.get()))
                            .pattern("121")
                            .pattern("343")
                            .pattern("151")
                            .define('1', Tags.Items.STORAGE_BLOCKS_EMERALD)
                            .define('2', Items.GOLDEN_HELMET)
                            .define('3', ItemTags.BANNERS)
                            .define('4', Items.GOAT_HORN)
                            .define('5', AEItems.ENCHANTMENT_VESSEL.get()));

            enchantedBookRecipe(
                    withConditions(
                            output,
                            new ConfigCondition(ConfigID.ENGINEERING),
                            new NotCondition(new TagEmptyCondition(AETags.Items.KNOWN_WRENCHES.location()))),
                    AEEnchantments.ENGINEERING,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.ENCHANTMENT_VESSEL.get()), has(AEItems.ENCHANTMENT_VESSEL.get()))
                            .pattern("121")
                            .pattern("343")
                            .pattern("151")
                            .define('1', Tags.Items.STORAGE_BLOCKS_COPPER)
                            .define('2', Items.SMITHING_TABLE)
                            .define('3', Items.PISTON)
                            .define('4', AETags.Items.KNOWN_WRENCHES)
                            .define('5', AEItems.ENCHANTMENT_VESSEL.get()));

            enchantedBookRecipe(
                    withConditions(output, new ConfigCondition(ConfigID.ELECTRIFICATION)),
                    AEEnchantments.ELECTRIFICATION,
                    builder -> builder.unlockedBy(
                                    getHasName(AEItems.ENCHANTMENT_VESSEL.get()), has(AEItems.ENCHANTMENT_VESSEL.get()))
                            .pattern("121")
                            .pattern("343")
                            .pattern("151")
                            .define('1', Tags.Items.STORAGE_BLOCKS_REDSTONE)
                            .define('2', Items.LIGHTNING_ROD)
                            .define('3', Tags.Items.STORAGE_BLOCKS_COPPER)
                            .define('4', Items.REDSTONE_LAMP)
                            .define('5', AEItems.ENCHANTMENT_VESSEL.get()));
        }

        {
            var vanillaBooks = withConditions(output, new ConfigCondition(ConfigID.VANILLA_ENCHANTED_BOOKS));
            vanillaBookRecipe(
                    vanillaBooks, Enchantments.ALL_DAMAGE_PROTECTION, false, Ingredient.of(Tags.Items.INGOTS_IRON));
            vanillaBookRecipe(vanillaBooks, Enchantments.FALL_PROTECTION, false, Ingredient.of(Tags.Items.FEATHERS));
            vanillaBookRecipe(vanillaBooks, Enchantments.RESPIRATION, false, Ingredient.of(Items.KELP));
            vanillaBookRecipe(vanillaBooks, Enchantments.DEPTH_STRIDER, false, Ingredient.of(ItemTags.FISHES));
            vanillaBookRecipe(vanillaBooks, Enchantments.UNBREAKING, false, Ingredient.of(Tags.Items.OBSIDIAN));
            vanillaBookRecipe(
                    vanillaBooks, Enchantments.BLOCK_EFFICIENCY, false, Ingredient.of(Tags.Items.DUSTS_REDSTONE));
            vanillaBookRecipe(vanillaBooks, Enchantments.BLOCK_FORTUNE, false, Ingredient.of(Tags.Items.GEMS_LAPIS));
            vanillaBookRecipe(vanillaBooks, Enchantments.SILK_TOUCH, false, Ingredient.of(AETags.Items.QUARTZES));
            vanillaBookRecipe(vanillaBooks, Enchantments.SHARPNESS, false, Ingredient.of(Items.FLINT));
            vanillaBookRecipe(vanillaBooks, Enchantments.SMITE, false, Ingredient.of(Items.ROTTEN_FLESH));
            vanillaBookRecipe(vanillaBooks, Enchantments.MOB_LOOTING, false, Ingredient.of(Tags.Items.INGOTS_GOLD));
            vanillaBookRecipe(vanillaBooks, Enchantments.FIRE_ASPECT, false, Ingredient.of(Items.TORCH));
            vanillaBookRecipe(vanillaBooks, Enchantments.POWER_ARROWS, false, Ingredient.of(ItemTags.ARROWS));
            vanillaBookRecipe(vanillaBooks, Enchantments.INFINITY_ARROWS, false, Ingredient.of(Tags.Items.TOOLS_BOWS));
            vanillaBookRecipe(vanillaBooks, Enchantments.MENDING, true, Ingredient.of(Tags.Items.GEMS_DIAMOND));
            vanillaBookRecipe(vanillaBooks, Enchantments.BINDING_CURSE, true, Ingredient.of(Items.CHAIN));
            vanillaBookRecipe(vanillaBooks, Enchantments.VANISHING_CURSE, true, Ingredient.of(Items.FIRE_CHARGE));
        }

        {
            InscriberRecipeBuilder.inscribe(AETags.Items.GEMS_ARCANE_QUARTZ, AEItems.ARCANE_QUARTZ_TINY_DUST.get(), 1)
                    .save(
                            withConditions(output, new ModLoadedCondition("ae2")),
                            ModUtils.loc("arcane_quartz_inscribing"));
            InscriberRecipeBuilder.inscribe(AEItems.GROWN_ARCANE_QUARTZ.get(), AEItems.ARCANE_QUARTZ_DUST.get(), 1)
                    .save(
                            withConditions(output, new ModLoadedCondition("ae2")),
                            ModUtils.loc("grown_arcane_quartz_inscribing"));
            TransformRecipeBuilder.transform(
                    withConditions(output, new ModLoadedCondition("ae2")),
                    ModUtils.loc("lavaproof_arcane_quartz_transformation"),
                    AEItems.LUMINITE.get(),
                    1,
                    TransformCircumstance.fluid(FluidTags.LAVA),
                    AEItems.LAVAPROOF_ARCANE_QUARTZ.get());
            ItemStackToItemStackRecipeBuilder.crushing(
                            IngredientCreatorAccess.item().from(AETags.Items.GEMS_ARCANE_QUARTZ),
                            new ItemStack(AEItems.ARCANE_QUARTZ_TINY_DUST.get()))
                    .build(
                            withConditions(output, new ModLoadedCondition("mekanism")),
                            ModUtils.loc("arcane_quartz_crushing"));
            ItemStackToItemStackRecipeBuilder.crushing(
                            IngredientCreatorAccess.item().from(AEItems.GROWN_ARCANE_QUARTZ.get()),
                            new ItemStack(AEItems.ARCANE_QUARTZ_DUST.get()))
                    .build(
                            withConditions(output, new ModLoadedCondition("mekanism")),
                            ModUtils.loc("grown_arcane_quartz_crushing"));
        }
    }

    private static String getPath(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).getPath();
    }

    private static Ingredient potion(Potion potion) {
        var tag = new CompoundTag();
        tag.putString(
                PotionUtils.TAG_POTION, ForgeRegistries.POTIONS.getKey(potion).toString());
        return PartialNBTIngredient.of(Items.POTION, tag);
    }

    private static CompoundTag storedEnchantment(Enchantment enchantment, int level) {
        return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, level))
                .getTag();
    }

    private static Ingredient enchantedBook(Enchantment enchantment, int level) {
        return PartialNBTIngredient.of(Items.ENCHANTED_BOOK, storedEnchantment(enchantment, level));
    }

    /** 1.21の「c:dyed/black」タグの代わり */
    private static Ingredient blackItems() {
        return Ingredient.of(
                Items.BLACK_WOOL,
                Items.BLACK_CARPET,
                Items.BLACK_BED,
                Items.BLACK_BANNER,
                Items.BLACK_CONCRETE,
                Items.BLACK_CONCRETE_POWDER,
                Items.BLACK_TERRACOTTA,
                Items.BLACK_GLAZED_TERRACOTTA,
                Items.BLACK_STAINED_GLASS,
                Items.BLACK_STAINED_GLASS_PANE,
                Items.BLACK_CANDLE,
                Items.BLACK_SHULKER_BOX);
    }

    private void enchantedBookRecipe(
            Consumer<FinishedRecipe> output, ResourceKey<Enchantment> key, Consumer<ShapedRecipeBuilder> consumer) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.ENCHANTED_BOOK);
        consumer.accept(builder);
        builder.save(
                withResultTag(output, storedEnchantment(AEEnchantmentRegistry.get(key), 1)),
                ModUtils.loc("enchanted_book_" + key.location().getPath()));
    }

    private void vanillaBookRecipe(
            Consumer<FinishedRecipe> output, Enchantment enchantment, boolean treasure, Ingredient material) {
        Ingredient arcaneQuartz = Ingredient.of(AETags.Items.GEMS_ARCANE_QUARTZ);
        Ingredient shard = Ingredient.of(AEItems.ENCHANTMENT_SHARD.get());
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.ENCHANTED_BOOK)
                .requires(treasure ? arcaneQuartz : shard)
                .requires(Items.BOOK)
                .requires(material)
                .unlockedBy(
                        getHasName(treasure ? AEItems.ARCANE_QUARTZ.get() : AEItems.ENCHANTMENT_SHARD.get()),
                        treasure ? has(AETags.Items.GEMS_ARCANE_QUARTZ) : has(AEItems.ENCHANTMENT_SHARD.get()))
                .save(
                        withResultTag(output, storedEnchantment(enchantment, 1)),
                        ModUtils.loc("enchanted_book_"
                                + ForgeRegistries.ENCHANTMENTS
                                        .getKey(enchantment)
                                        .getPath()));
    }

    private static Consumer<FinishedRecipe> withConditions(Consumer<FinishedRecipe> output, ICondition... conditions) {
        return recipe -> output.accept(new WrappedRecipe(recipe, List.of(conditions), null));
    }

    /** 1.20.1のビルダーには、完成品にNBTを付ける機能が無い */
    private static Consumer<FinishedRecipe> withResultTag(Consumer<FinishedRecipe> output, CompoundTag tag) {
        return recipe -> output.accept(new WrappedRecipe(recipe, List.of(), tag));
    }
}
