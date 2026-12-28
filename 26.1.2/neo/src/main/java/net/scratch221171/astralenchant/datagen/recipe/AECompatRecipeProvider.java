package net.scratch221171.astralenchant.datagen.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEItems;
import org.jspecify.annotations.NonNull;

/**
 * 他modの機械で使うレシピ。
 * <p>
 * 26.1.2では連携先がまだベータ版なので、コンパイル時に依存せずJSONを直接書き出す。
 * MekanismとCreateは26.1.2版が出ていないため、まだ用意していない。
 */
public class AECompatRecipeProvider implements DataProvider {

    private static final String AE2 = "ae2";
    private static final String ORITECH = "oritech";

    private final PackOutput.PathProvider pathProvider;

    public AECompatRecipeProvider(PackOutput output) {
        this.pathProvider = output.createRegistryElementsPathProvider(Registries.RECIPE);
    }

    @Override
    public @NonNull CompletableFuture<?> run(@NonNull CachedOutput cache) {
        var tasks = new ArrayList<CompletableFuture<?>>();
        var arcaneQuartz = tag(AETags.Items.GEMS_ARCANE_QUARTZ);
        var grownArcaneQuartz = item(AEItems.GROWN_ARCANE_QUARTZ);
        var lavaproofArcaneQuartz = item(AEItems.LAVAPROOF_ARCANE_QUARTZ);

        save(tasks, cache, "arcane_quartz_inscribing", inscribing(arcaneQuartz, AEItems.ARCANE_QUARTZ_TINY_DUST));
        save(tasks, cache, "grown_arcane_quartz_inscribing", inscribing(grownArcaneQuartz, AEItems.ARCANE_QUARTZ_DUST));
        save(tasks, cache, "lavaproof_arcane_quartz_transformation", lavaTransformation(lavaproofArcaneQuartz));

        for (String machine : List.of("pulverizer", "fragment_forge")) {
            int time = machine.equals("pulverizer") ? 100 : 40;
            save(
                    tasks,
                    cache,
                    "oritech/" + machine + "/" + ID.ARCANE_QUARTZ,
                    oritech(machine, arcaneQuartz, AEItems.ARCANE_QUARTZ_TINY_DUST, time));
            save(
                    tasks,
                    cache,
                    "oritech/" + machine + "/" + ID.GROWN_ARCANE_QUARTZ,
                    oritech(machine, grownArcaneQuartz, AEItems.ARCANE_QUARTZ_DUST, time));
        }
        var centrifuge = oritech("centrifuge_fluid", lavaproofArcaneQuartz, AEItems.LUMINITE, 100);
        var fluid = new JsonObject();
        fluid.addProperty("amount", 250);
        fluid.addProperty("ingredient", "minecraft:lava");
        centrifuge.add("fluidInput", fluid);
        save(tasks, cache, "oritech/centrifuge_fluid/" + ID.LAVAPROOF_ARCANE_QUARTZ, centrifuge);

        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static JsonObject inscribing(JsonElement input, ItemLike result) {
        var recipe = recipe(AE2, "inscriber");
        var ingredients = new JsonObject();
        ingredients.add("middle", input);
        recipe.add("ingredients", ingredients);
        recipe.addProperty("mode", "inscribe");
        recipe.add("result", result(result));
        return recipe;
    }

    private static JsonObject lavaTransformation(JsonElement input) {
        var recipe = recipe(AE2, "transform");
        var circumstance = new JsonObject();
        circumstance.addProperty("type", "fluid");
        circumstance.addProperty("tag", "minecraft:lava");
        recipe.add("circumstance", circumstance);
        recipe.add("ingredients", array(input));
        recipe.add("result", result(AEItems.LUMINITE));
        return recipe;
    }

    private static JsonObject oritech(String type, JsonElement input, ItemLike result, int time) {
        var recipe = recipe(ORITECH, type);
        recipe.add("itemInputs", array(input));
        recipe.add("itemResults", array(result(result)));
        recipe.addProperty("time", time);
        return recipe;
    }

    /** 指定したmodがあるときだけ読み込まれるレシピ */
    private static JsonObject recipe(String modId, String type) {
        var condition = new JsonObject();
        condition.addProperty("type", "neoforge:mod_loaded");
        condition.addProperty("modid", modId);
        var recipe = new JsonObject();
        recipe.add("neoforge:conditions", array(condition));
        recipe.addProperty("type", modId + ":" + type);
        return recipe;
    }

    private static JsonArray array(JsonElement element) {
        var array = new JsonArray();
        array.add(element);
        return array;
    }

    private static JsonElement tag(TagKey<Item> tag) {
        return new JsonPrimitive("#" + tag.location());
    }

    private static JsonElement item(ItemLike item) {
        return new JsonPrimitive(id(item));
    }

    private static JsonObject result(ItemLike item) {
        var result = new JsonObject();
        result.addProperty("id", id(item));
        return result;
    }

    private static String id(ItemLike item) {
        return item.asItem().builtInRegistryHolder().key().identifier().toString();
    }

    private void save(List<CompletableFuture<?>> tasks, CachedOutput cache, String path, JsonObject recipe) {
        tasks.add(DataProvider.saveStable(cache, recipe, pathProvider.json(ModUtils.loc(path))));
    }

    @Override
    public @NonNull String getName() {
        return "Astral Enchant Compat Recipes";
    }
}
