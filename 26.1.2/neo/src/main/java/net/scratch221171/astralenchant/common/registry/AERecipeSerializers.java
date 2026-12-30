package net.scratch221171.astralenchant.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.recipe.SealingWaxRecipe;

public class AERecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTER =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Constants.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SealingWaxRecipe>> SEALING_WAX =
            REGISTER.register(
                    ID.GLIMMERING_SEALING_WAX,
                    () -> new RecipeSerializer<>(SealingWaxRecipe.MAP_CODEC, SealingWaxRecipe.STREAM_CODEC));

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
