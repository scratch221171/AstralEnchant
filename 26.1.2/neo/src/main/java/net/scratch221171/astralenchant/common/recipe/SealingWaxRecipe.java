package net.scratch221171.astralenchant.common.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.scratch221171.astralenchant.common.registry.AEItems;
import net.scratch221171.astralenchant.common.registry.AERecipeSerializers;
import org.jspecify.annotations.NonNull;

/** エンチャントの輝きの有無を反転する */
public class SealingWaxRecipe extends CustomRecipe {
    private static final SealingWaxRecipe INSTANCE = new SealingWaxRecipe();

    public static final MapCodec<SealingWaxRecipe> MAP_CODEC = MapCodec.unit(INSTANCE);

    public static final StreamCodec<RegistryFriendlyByteBuf, SealingWaxRecipe> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public boolean matches(@NonNull CraftingInput input, @NonNull Level level) {
        return !findTarget(input).isEmpty();
    }

    @Override
    public @NonNull ItemStack assemble(@NonNull CraftingInput input) {
        return toggleGlint(findTarget(input));
    }

    /** 中身入りのバケツなどは、容器ごと結果になる */
    @Override
    public @NonNull NonNullList<ItemStack> getRemainingItems(@NonNull CraftingInput input) {
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    @Override
    public @NonNull RecipeSerializer<SealingWaxRecipe> getSerializer() {
        return AERecipeSerializers.SEALING_WAX.get();
    }

    private static ItemStack findTarget(CraftingInput input) {
        if (input.ingredientCount() != 2) return ItemStack.EMPTY;
        boolean hasWax = false;
        ItemStack target = ItemStack.EMPTY;
        for (ItemStack stack : input.items()) {
            if (stack.is(AEItems.GLIMMERING_SEALING_WAX)) {
                hasWax = true;
            } else if (!stack.isEmpty()) {
                target = stack;
            }
        }
        return hasWax ? target : ItemStack.EMPTY;
    }

    private static ItemStack toggleGlint(ItemStack original) {
        ItemStack stack = original.copyWithCount(1);
        // 元の見た目に戻ったアイテムが、普通のものと重ねられるようにする
        stack.set(
                DataComponents.ENCHANTMENT_GLINT_OVERRIDE,
                stack.getPrototype().get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE));
        if (stack.hasFoil() == original.hasFoil()) {
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, !original.hasFoil());
        }
        return stack;
    }
}
