package net.scratch221171.astralenchant.common.recipe;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.event.AnvilLandEvent;
import net.scratch221171.astralenchant.common.recipe.handler.AnvilCrushingRecipeHandler;

@Mod.EventBusSubscriber(modid = Constants.MODID)
public class RecipeEvents {
    @SubscribeEvent
    public static void onAnvilLand(AnvilLandEvent e) {
        AnvilCrushingRecipeHandler.anvilCrushing(e);
    }
}
