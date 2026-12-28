package net.scratch221171.astralenchant.compat.appleskin.handler.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.scratch221171.astralenchant.client.gui.food.NumericFoodDisplayRenderer;
import net.scratch221171.astralenchant.compat.appleskin.FoodPrediction;
import net.scratch221171.astralenchant.config.ClientConfig;
import net.scratch221171.astralenchant.mixin.compat.client.appleskin.HUDOverlayHandlerAccessor;
import squeek.appleskin.api.event.HUDOverlayEvent;
import squeek.appleskin.client.HUDOverlayHandler;

public final class NumericFoodDisplayClientHandler {

    public static final int HIDDEN_TEXT_COLOR = 0xFFFF55;
    public static final ResourceLocation APPLE_SKIN_ICONS = new ResourceLocation("appleskin", "textures/icons.png");

    private static final HUDOverlayHandler APPLE_SKIN = new HUDOverlayHandler();

    /** AppleSkinは元の満腹度が描かれた後(Post)に表示を追加する。元の満腹度を隠すとPostが発生しないので、代わりに呼び出す */
    public static void renderAppleSkinOverlay(RenderGuiOverlayEvent.Pre event) {
        APPLE_SKIN.onRenderGuiOverlayPost(new RenderGuiOverlayEvent.Post(
                event.getWindow(), event.getGuiGraphics(), event.getPartialTick(), event.getOverlay()));
    }

    public static void renderNumericSaturation(HUDOverlayEvent.Saturation event) {
        Player player = Minecraft.getInstance().player;
        if (!NumericFoodDisplayRenderer.isEnabled(player)) return;
        event.setCanceled(true);

        int cap = NumericFoodDisplayRenderer.getFoodLevelCap(player);
        int saturationLevel = Math.round(event.saturationLevel);

        NumericFoodDisplayRenderer.DisplayText dt = NumericFoodDisplayRenderer.buildDisplayText(saturationLevel, cap);
        NumericFoodDisplayRenderer.BlockLayout layout = NumericFoodDisplayRenderer.drawScaledBlock(
                event.guiGraphics,
                dt.value(),
                dt.suffix(),
                NumericFoodDisplayRenderer.States.anchorRightX,
                NumericFoodDisplayRenderer.States.anchorTopY,
                APPLE_SKIN_ICONS,
                HIDDEN_TEXT_COLOR);

        FoodPrediction.Result prediction = FoodPrediction.queryHeldFood(player);
        if (prediction == null) return;

        int foodLevel = player.getFoodData().getFoodLevel();
        int newFoodValue = foodLevel + prediction.nutritionGain();
        float newSaturationValue = event.saturationLevel + prediction.saturationGain();
        float saturationGained =
                newSaturationValue > newFoodValue ? newFoodValue - event.saturationLevel : prediction.saturationGain();

        int predictedHiddenLevel = Math.min(cap, Math.round(event.saturationLevel + saturationGained));
        int hiddenDelta = predictedHiddenLevel - saturationLevel;

        drawFlashingSuffix(
                event.guiGraphics,
                (ClientConfig.FoodLevelDisplay.PERCENTAGE_STYLE.getAsBoolean()
                        ? Mth.positiveCeilDiv(hiddenDelta * 100, cap)
                        : hiddenDelta),
                layout.valueRightEdgeX(),
                NumericFoodDisplayRenderer.States.anchorTopY - 8,
                HIDDEN_TEXT_COLOR,
                HUDOverlayHandlerAccessor.getAlpha());
    }

    public static void renderNumericRestoredHunger(HUDOverlayEvent.HungerRestored event) {
        Player player = Minecraft.getInstance().player;
        if (!NumericFoodDisplayRenderer.isEnabled(player)) return;
        event.setCanceled(true);

        int foodLevel = event.currentFoodLevel;
        int cap = NumericFoodDisplayRenderer.getFoodLevelCap(player);

        FoodPrediction.Result prediction = FoodPrediction.queryHeldFood(player);
        if (prediction != null) {
            int foodDelta = Math.min(cap, foodLevel + prediction.nutritionGain()) - foodLevel;
            drawFlashingSuffix(
                    event.guiGraphics,
                    (ClientConfig.FoodLevelDisplay.PERCENTAGE_STYLE.getAsBoolean()
                            ? Mth.positiveCeilDiv(foodDelta * 100, cap)
                            : foodDelta),
                    NumericFoodDisplayRenderer.States.normalValueRightEdgeX,
                    NumericFoodDisplayRenderer.States.anchorTopY - 8,
                    0xFFFFFF,
                    HUDOverlayHandlerAccessor.getAlpha());
        }
    }

    static void drawFlashingSuffix(GuiGraphics guiGraphics, int delta, int rightX, int y, int color, float alpha) {
        if (delta <= 0) return;

        int alphaByte = Math.round(alpha * 255);
        if (alphaByte < 4) return;

        String text = "+" + delta;
        int textWidth = Minecraft.getInstance().font.width(text);
        int x = rightX - textWidth;

        int argb = (alphaByte << 24) | (color & 0xFFFFFF);
        NumericFoodDisplayRenderer.drawOutlinedText(guiGraphics, text, x, y, argb);
    }
}
