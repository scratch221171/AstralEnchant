package net.scratch221171.astralenchant.datagen.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** 他のビルダーが作ったレシピに、読み込む条件と完成品のNBTを書き足す。 */
record WrappedRecipe(
        FinishedRecipe original,
        List<ICondition> conditions,
        @Nullable CompoundTag resultTag) implements FinishedRecipe {
    @Override
    public void serializeRecipeData(@NotNull JsonObject json) {
        original.serializeRecipeData(json);
        if (resultTag != null) json.getAsJsonObject("result").addProperty("nbt", resultTag.toString());
        addConditions(json);
    }

    @Override
    public @Nullable JsonObject serializeAdvancement() {
        var json = original.serializeAdvancement();
        if (json != null) addConditions(json);
        return json;
    }

    private void addConditions(JsonObject json) {
        if (conditions.isEmpty()) return;
        var array = new JsonArray();
        conditions.forEach(condition -> array.add(CraftingHelper.serialize(condition)));
        json.add("conditions", array);
    }

    @Override
    public @NotNull ResourceLocation getId() {
        return original.getId();
    }

    @Override
    public @NotNull RecipeSerializer<?> getType() {
        return original.getType();
    }

    @Override
    public @Nullable ResourceLocation getAdvancementId() {
        return original.getAdvancementId();
    }
}
