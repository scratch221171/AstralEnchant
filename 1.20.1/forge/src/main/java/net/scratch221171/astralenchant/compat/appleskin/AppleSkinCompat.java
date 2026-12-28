package net.scratch221171.astralenchant.compat.appleskin;

import net.minecraftforge.common.MinecraftForge;
import net.scratch221171.astralenchant.client.gui.food.NumericFoodDisplayClientEvents;
import net.scratch221171.astralenchant.compat.appleskin.handler.client.NumericFoodDisplayClientHandler;

public class AppleSkinCompat {
    public static void registerAppleSkinClientEvents() {
        MinecraftForge.EVENT_BUS.addListener(NumericFoodDisplayClientHandler::renderNumericSaturation);
        MinecraftForge.EVENT_BUS.addListener(NumericFoodDisplayClientHandler::renderNumericRestoredHunger);
        NumericFoodDisplayClientEvents.afterRender = NumericFoodDisplayClientHandler::renderAppleSkinOverlay;
    }
}
