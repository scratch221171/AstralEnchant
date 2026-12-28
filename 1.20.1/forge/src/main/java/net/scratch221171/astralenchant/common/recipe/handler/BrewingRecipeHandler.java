package net.scratch221171.astralenchant.common.recipe.handler;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.registries.ForgeRegistries;
import net.scratch221171.astralenchant.common.component.AEItemData;
import net.scratch221171.astralenchant.common.recipe.PotionMixRecipe;
import net.scratch221171.astralenchant.common.registry.AEItems;

public class BrewingRecipeHandler {
    public static void registerBrewingRecipes() {
        add(processingIngredient(0f), potion(Potions.LONG_REGENERATION), processingStack(0.25f));
        add(processingIngredient(0.25f), potion(Potions.STRONG_HEALING), processingStack(0.5f));
        add(processingIngredient(0.5f), potion(Potions.LONG_FIRE_RESISTANCE), processingStack(0.75f));
        add(
                processingIngredient(0.75f),
                potion(Potions.STRONG_STRENGTH),
                new ItemStack(AEItems.GROWN_ARCANE_QUARTZ.get()));

        // アレイの羽: 奇妙なポーションは再生に、水入り瓶はありふれたポーションになる(バニラの醸造素材と同じ)
        BrewingRecipeRegistry.addRecipe(
                new PotionMixRecipe(Potions.AWKWARD, AEItems.ALLAY_WING.get(), Potions.REGENERATION));
        BrewingRecipeRegistry.addRecipe(new PotionMixRecipe(Potions.WATER, AEItems.ALLAY_WING.get(), Potions.MUNDANE));
    }

    private static void add(Ingredient input, Ingredient ingredient, ItemStack output) {
        BrewingRecipeRegistry.addRecipe(input, ingredient, output);
    }

    private static Ingredient potion(Potion potion) {
        var tag = new CompoundTag();
        tag.putString(
                PotionUtils.TAG_POTION, ForgeRegistries.POTIONS.getKey(potion).toString());
        return PartialNBTIngredient.of(Items.POTION, tag);
    }

    private static Ingredient processingIngredient(float progress) {
        return PartialNBTIngredient.of(
                AEItems.BUDDING_ARCANIUM_INGOT.get(), AEItemData.processingProgressTag(progress));
    }

    private static ItemStack processingStack(float progress) {
        ItemStack stack = new ItemStack(AEItems.BUDDING_ARCANIUM_INGOT.get());
        AEItemData.setProcessingProgress(stack, progress);
        return stack;
    }
}
