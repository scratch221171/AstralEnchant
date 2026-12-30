package net.scratch221171.astralenchant.common.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.scratch221171.astralenchant.common.component.AEItemData;
import net.scratch221171.astralenchant.common.registry.AEItems;
import net.scratch221171.astralenchant.common.registry.AERecipeSerializers;
import org.jetbrains.annotations.NotNull;

/** エンチャントの輝きの有無を反転する */
public class SealingWaxRecipe extends CustomRecipe {

    public SealingWaxRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(@NotNull CraftingContainer input, @NotNull Level level) {
        return !findTarget(input).isEmpty();
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingContainer input, @NotNull RegistryAccess registries) {
        return toggleGlint(findTarget(input));
    }

    /** 中身入りのバケツなどは、容器ごと結果になる */
    @Override
    public @NotNull NonNullList<ItemStack> getRemainingItems(@NotNull CraftingContainer input) {
        return NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return AERecipeSerializers.SEALING_WAX.get();
    }

    private static ItemStack findTarget(CraftingContainer input) {
        boolean hasWax = false;
        ItemStack target = ItemStack.EMPTY;
        for (ItemStack stack : input.getItems()) {
            if (stack.isEmpty()) continue;
            if (!hasWax && stack.is(AEItems.GLIMMERING_SEALING_WAX.get())) {
                hasWax = true;
            } else if (target.isEmpty()) {
                target = stack;
            } else {
                return ItemStack.EMPTY;
            }
        }
        return hasWax && !target.is(AEItems.GLIMMERING_SEALING_WAX.get()) ? target : ItemStack.EMPTY;
    }

    private static ItemStack toggleGlint(ItemStack original) {
        ItemStack stack = original.copyWithCount(1);
        // 元の見た目に戻ったアイテムが、普通のものと重ねられるようにする
        AEItemData.setGlint(stack, null);
        if (stack.hasFoil() == original.hasFoil()) AEItemData.setGlint(stack, !original.hasFoil());
        return stack;
    }
}
