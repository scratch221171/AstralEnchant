package net.scratch221171.astralenchant.common.recipe;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import org.jetbrains.annotations.NotNull;

/** ポーションの種類だけを変える醸造。通常・スプラッシュ・残留のどの瓶でも、瓶の種類はそのまま残る。 */
public record PotionMixRecipe(Potion input, Item ingredient, Potion output) implements IBrewingRecipe {
    @Override
    public boolean isInput(@NotNull ItemStack stack) {
        return (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION))
                && PotionUtils.getPotion(stack) == input;
    }

    @Override
    public boolean isIngredient(ItemStack stack) {
        return stack.is(ingredient);
    }

    @Override
    public @NotNull ItemStack getOutput(@NotNull ItemStack stack, @NotNull ItemStack ingredientStack) {
        if (!isInput(stack) || !isIngredient(ingredientStack)) return ItemStack.EMPTY;
        return PotionUtils.setPotion(new ItemStack(stack.getItem()), output);
    }
}
