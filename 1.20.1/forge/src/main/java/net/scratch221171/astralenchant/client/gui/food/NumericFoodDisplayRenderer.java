package net.scratch221171.astralenchant.client.gui.food;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.scratch221171.astralenchant.common.registry.AEAttributes;
import net.scratch221171.astralenchant.config.ClientConfig;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class NumericFoodDisplayRenderer {

    /** バニラのアイコン画像(gui/icons.png)の中で、満腹度が並んでいる行と、各アイコンの位置 */
    private static final ResourceLocation ICONS = new ResourceLocation("textures/gui/icons.png");

    private static final int FOOD_V = 27;
    private static final int FOOD_EMPTY_U = 16, FOOD_FULL_U = 52;
    private static final int FOOD_EMPTY_HUNGER_U = 133, FOOD_FULL_HUNGER_U = 88;

    private static final int ICON_SIZE = 9;
    private static final float MIN_BLOCK_SCALE = 0.5f;
    private static final int MAX_BLOCK_WIDTH = 42;

    public static void render(@NotNull GuiGraphics guiGraphics) {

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
        var gui = (ForgeGui) mc.gui;
        int top = screenHeight - gui.rightHeight;
        gui.rightHeight += 10;

        DisplayText dt = buildDisplayText(foodLevel, cap);
        BlockLayout layout = drawScaledBlock(guiGraphics, dt.value(), dt.suffix(), right, top, null, 0xFFFFFF);
        States.anchorRightX = layout.nextAnchorX();
        States.anchorTopY = top;
        States.normalValueRightEdgeX = layout.valueRightEdgeX();
    }

    /** 満腹度の上限。割り算に使うため必ず1以上を返す */
    public static int getFoodLevelCap(Player player) {
        return Math.max(1, (int) (20 * player.getAttributeValue(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER.get())));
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
                    case CONDITIONAL -> player.getAttributeValue(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER.get()) != 1;
                };
    }

    public static void drawOutlinedText(GuiGraphics guiGraphics, String text, int x, int y, int color) {
        var font = Minecraft.getInstance().font;
        // alphaを取り出す
        int black = color & 0xFF000000;
        guiGraphics.drawString(font, text, x - 1, y, black, false);
        guiGraphics.drawString(font, text, x + 1, y, black, false);
        guiGraphics.drawString(font, text, x, y - 1, black, false);
        guiGraphics.drawString(font, text, x, y + 1, black, false);
        guiGraphics.drawString(font, text, x, y, color, false);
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
     * hiddenIconTexture が null なら通常アイコン、
     * 非nullならAppleSkinアイコンシート(u=3*ICON_SIZE固定)を使用する。
     */
    public static BlockLayout drawScaledBlock(
            GuiGraphics guiGraphics,
            String valueText,
            String suffixText,
            int rightX,
            int y,
            ResourceLocation hiddenIconTexture,
            int textColor) {
        Minecraft mc = Minecraft.getInstance();
        String fullText = valueText + suffixText;
        int textWidth = mc.font.width(fullText);
        int valueWidth = mc.font.width(valueText);
        int blockWidth = ICON_SIZE + 2 + textWidth;

        float scale =
                blockWidth > MAX_BLOCK_WIDTH ? Math.max(MIN_BLOCK_SCALE, MAX_BLOCK_WIDTH / (float) blockWidth) : 1.0f;

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(rightX, y, 0);
        guiGraphics.pose().scale(scale, scale, 1.0f);

        int localIconX = -blockWidth;
        boolean hasHunger = mc.player != null && mc.player.hasEffect(MobEffects.HUNGER);
        blitVanillaIcon(guiGraphics, hasHunger ? FOOD_EMPTY_HUNGER_U : FOOD_EMPTY_U, localIconX);
        // appleskin専用テクスチャ
        if (hiddenIconTexture != null) {
            guiGraphics.blit(hiddenIconTexture, localIconX, 0, 3 * ICON_SIZE, 0, ICON_SIZE, ICON_SIZE);
        } else {
            blitVanillaIcon(guiGraphics, hasHunger ? FOOD_FULL_HUNGER_U : FOOD_FULL_U, localIconX);
        }

        int localTextX = localIconX + ICON_SIZE + 2;
        drawOutlinedText(guiGraphics, fullText, localTextX, 1, textColor);

        guiGraphics.pose().popPose();

        int nextAnchorX = rightX - Math.round(blockWidth * scale) - 1;
        // "aa"部分だけの右端(スケール適用済み)をスクリーン座標に変換
        int valueRightEdgeX = rightX - Math.round(scale * (textWidth - valueWidth));

        return new BlockLayout(nextAnchorX, valueRightEdgeX);
    }

    private static void blitVanillaIcon(GuiGraphics guiGraphics, int u, int x) {
        guiGraphics.blit(ICONS, x, 0, u, FOOD_V, ICON_SIZE, ICON_SIZE);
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
