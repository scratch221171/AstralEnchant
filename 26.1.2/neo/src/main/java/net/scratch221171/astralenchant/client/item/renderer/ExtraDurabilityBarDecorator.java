/*
 * Based on code from JustDireThings
 * https://github.com/Direwolf20-MC/JustDireThings
 *
 * Licensed under the MIT License.
 *
 * Original copyright (c) 2023 Direwolf20-MC
 */

package net.scratch221171.astralenchant.client.item.renderer;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;
import net.scratch221171.astralenchant.common.enchantment.handler.OverMendingHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEDataComponents;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.jetbrains.annotations.NotNull;

public class ExtraDurabilityBarDecorator implements IItemDecorator {
    @Override
    public boolean render(
            @NotNull GuiGraphicsExtractor guiGraphics,
            @NotNull Font font,
            @NotNull ItemStack stack,
            int xOffset,
            int yOffset) {
        int extra = stack.getOrDefault(AEDataComponents.EXTRA_DURABILITY, 0);
        if (extra > 0) {

            // Calculate positions based on whether the power bar is visible
            int BarY = stack.isBarVisible()
                    ? yOffset + 11
                    : yOffset + 13; // Adjust Y position based on power bar visibility
            int BarWidth = (int) Math.ceil(extra
                    / (float) Math.max(
                            extra,
                            OverMendingHandler.maxExtra(AEUtil.getEnchantmentLevel(AEEnchantments.OVER_MENDING, stack)))
                    * 13f); // fluidContainingItem.getFluidBarWidth(stack);

            long time = System.currentTimeMillis();
            int XPBarColor = ARGB.colorFromFloat(
                    1,
                    0.4f,
                    (float) (0.8f + 0.1f * Math.sin(time * 2 * Math.PI / 2048f)),
                    1); // fluidContainingItem.getFluidBarColor(stack);

            // Render fluid bar
            renderBar(guiGraphics, xOffset + 2, BarY, BarWidth, XPBarColor);

            return true;
        }
        return false;
    }

    private void renderBar(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int color) {
        // Render the background of the bar (black)
        guiGraphics.fill(RenderPipelines.GUI, x, y, x + 13, y + 2, 0xFF303030);

        // Render the fluid bar with the calculated width and color
        guiGraphics.fill(RenderPipelines.GUI, x, y, x + width, y + 1, color | 0xFF000000);
    }
}
