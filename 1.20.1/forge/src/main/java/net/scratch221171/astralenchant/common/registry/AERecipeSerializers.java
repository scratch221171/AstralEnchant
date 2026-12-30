package net.scratch221171.astralenchant.common.registry;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.recipe.SealingWaxRecipe;

public class AERecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Constants.MODID);

    public static final RegistryObject<RecipeSerializer<SealingWaxRecipe>> SEALING_WAX = REGISTER.register(
            ID.GLIMMERING_SEALING_WAX, () -> new SimpleCraftingRecipeSerializer<>(SealingWaxRecipe::new));

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
