package net.scratch221171.astralenchant.client.gui.food;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.scratch221171.astralenchant.common.registry.AEAttributes;
import net.scratch221171.astralenchant.config.ClientConfig;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public final class NumericFoodDisplayRenderer {

    private static final Identifier FOOD_FULL_SPRITE = Identifier.withDefaultNamespace("hud/food_full");
    private static final Identifier FOOD_EMPTY_SPRITE = Identifier.withDefaultNamespace("hud/food_empty");
    private static final Identifier FOOD_FULL_HUNGER_SPRITE = Identifier.withDefaultNamespace("hud/food_full_hunger");
    private static final Identifier FOOD_EMPTY_HUNGER_SPRITE = Identifier.withDefaultNamespace("hud/food_empty_hunger");

    private static final int ICON_SIZE = 9;
    private static final float MIN_BLOCK_SCALE = 0.5f;
    private static final int MAX_BLOCK_WIDTH = 42;

    public static void render(@NonNull GuiGraphicsExtractor guiGraphics) {

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !shouldRender(mc)) return;

        FoodData foodData = player.getFoodData();

        int foodLevel = foodData.getFoodLevel();
        int cap = getFoodLevelCap(player);

        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        int right = screenWidth / 2 + 90;
        // 元のFOOD_LEVELレイヤーをキャンセルしているので、代わりにrightHeightを進めないと空気の泡と重なる
        int top = screenHeight - mc.gui.rightHeight;
        mc.gui.rightHeight += 10;

        DisplayText dt = buildDisplayText(foodLevel, cap);
        BlockLayout layout = drawScaledBlock(guiGraphics, dt.value(), dt.suffix(), right, top, null, 0xFFFFFFFF);
        States.anchorRightX = layout.nextAnchorX();
        States.anchorTopY = top;
        States.normalValueRightEdgeX = layout.valueRightEdgeX();
    }

    /** 満腹度の上限。割り算に使うため必ず1以上を返す */
    public static int getFoodLevelCap(Player player) {
        return Math.max(1, (int) (20 * player.getAttributeValue(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER)));
    }

    public static boolean shouldRender(Minecraft mc) {
        return isEnabled(mc.player)
                && !mc.options.hideGui
                && mc.gameMode != null
                && mc.gameMode.canHurtPlayer()
                && !(mc.player.getVehicle() != null && mc.player.getVehicle().showVehicleHealth());
    }

    public static boolean isEnabled(@Nullable Player player) {
        return player != null
                && switch (ClientConfig.FoodLevelDisplay.DISPLAY_CONDITION.get()) {
                    case ALWAYS -> true;
                    case NEVER -> false;
                    case CONDITIONAL -> player.getAttributeValue(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER) != 1;
                };
    }

    public static void drawOutlinedText(GuiGraphicsExtractor guiGraphics, String text, int x, int y, int color) {
        var font = Minecraft.getInstance().font;
        // alphaを取り出す
        int black = color & 0xFF000000;
        guiGraphics.text(font, text, x - 1, y, black, false);
        guiGraphics.text(font, text, x + 1, y, black, false);
        guiGraphics.text(font, text, x, y - 1, black, false);
        guiGraphics.text(font, text, x, y + 1, black, false);
        guiGraphics.text(font, text, x, y, color, false);
    }

    public static String formatCount(int value) {
        if (value >= 1_000_000) {
            return String.format("%.1fM", value / 1_000_000f);
        }
        if (value >= 1_000) {
            return String.format("%.1fk", value / 1_000f);
        }
        return String.valueOf(value);
    }

    /**
     * アイコン+アウトライン付きテキストを1ブロック描画する。
     * ブロック幅がMAX_BLOCK_WIDTHを超える場合、右端(rightX, y)を基準にスケールダウンする。
     * hiddenIconTexture が null なら通常アイコン(FOOD_FULL_SPRITE)、
     * 非nullならAppleSkinアイコンシート(u=3*ICON_SIZE固定)を使用する。
     */
    public static BlockLayout drawScaledBlock(
            GuiGraphicsExtractor guiGraphics,
            String valueText,
            String suffixText,
            int rightX,
            int y,
            Identifier hiddenIconTexture,
            int textColor) {
        Minecraft mc = Minecraft.getInstance();
        String fullText = valueText + suffixText;
        int textWidth = mc.font.width(fullText);
        int valueWidth = mc.font.width(valueText);
        int blockWidth = ICON_SIZE + 2 + textWidth;

        float scale =
                blockWidth > MAX_BLOCK_WIDTH ? Math.max(MIN_BLOCK_SCALE, MAX_BLOCK_WIDTH / (float) blockWidth) : 1.0f;

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(rightX, y);
        guiGraphics.pose().scale(scale, scale);

        int localIconX = -blockWidth;
        boolean hasHunger = mc.player != null && mc.player.hasEffect(MobEffects.HUNGER);
        guiGraphics.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                hasHunger ? FOOD_EMPTY_HUNGER_SPRITE : FOOD_EMPTY_SPRITE,
                localIconX,
                0,
                ICON_SIZE,
                ICON_SIZE);
        // appleskin専用テクスチャ
        if (hiddenIconTexture != null) {
            guiGraphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    hiddenIconTexture,
                    localIconX,
                    0,
                    3 * ICON_SIZE,
                    0,
                    ICON_SIZE,
                    ICON_SIZE,
                    256,
                    256);
        } else {
            guiGraphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    hasHunger ? FOOD_FULL_HUNGER_SPRITE : FOOD_FULL_SPRITE,
                    localIconX,
                    0,
                    ICON_SIZE,
                    ICON_SIZE);
        }

        int localTextX = localIconX + ICON_SIZE + 2;
        drawOutlinedText(guiGraphics, fullText, localTextX, 1, textColor);

        guiGraphics.pose().popMatrix();

        int nextAnchorX = rightX - Math.round(blockWidth * scale) - 1;
        // "aa"部分だけの右端(スケール適用済み)をスクリーン座標に変換
        int valueRightEdgeX = rightX - Math.round(scale * (textWidth - valueWidth));

        return new BlockLayout(nextAnchorX, valueRightEdgeX);
    }

    public static DisplayText buildDisplayText(int level, int cap) {
        if (ClientConfig.FoodLevelDisplay.PERCENTAGE_STYLE.getAsBoolean()) {
            return new DisplayText(String.valueOf(Math.round(level * 100f / cap)), "%");
        }
        String suffix = ClientConfig.FoodLevelDisplay.SHOW_CAP.getAsBoolean() ? "/" + formatCount(cap) : "";
        return new DisplayText(formatCount(level), suffix);
    }

    public static final class States {
        public static int anchorRightX;
        public static int anchorTopY;
        public static int normalValueRightEdgeX;
    }

    public record BlockLayout(int nextAnchorX, int valueRightEdgeX) {}

    public record DisplayText(String value, String suffix) {}
}
