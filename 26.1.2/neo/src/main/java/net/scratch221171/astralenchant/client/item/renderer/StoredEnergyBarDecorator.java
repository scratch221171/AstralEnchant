package net.scratch221171.astralenchant.client.item.renderer;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.common.registry.AEDataComponents;
import org.jetbrains.annotations.NotNull;

public class StoredEnergyBarDecorator implements IItemDecorator {
    private static final int WIDTH = 13;
    // Mekanismの電力バーの色
    private static final int COLOR = 0xFF3CFE9A;

    @Override
    public boolean render(
            @NotNull GuiGraphicsExtractor guiGraphics,
            @NotNull Font font,
            @NotNull ItemStack stack,
            int xOffset,
            int yOffset) {
        int capacity = ElectrificationHandler.getCapacity(ElectrificationHandler.getLevel(stack));
        if (capacity <= 0) return false;

        int x = xOffset + 2;
        // 耐久値と追加の耐久値のバーの上に重ねる
        int y = yOffset + 13;
        if (stack.isBarVisible()) y -= 2;
        if (stack.getOrDefault(AEDataComponents.EXTRA_DURABILITY, 0) > 0) y -= 2;
        int width =
                (int) Math.ceil((double) WIDTH * ElectrificationHandler.getStoredEnergy(stack, capacity) / capacity);
        guiGraphics.fill(RenderPipelines.GUI, x, y, x + WIDTH, y + 2, 0xFF303030);
        guiGraphics.fill(RenderPipelines.GUI, x, y, x + width, y + 1, COLOR);
        return true;
    }
}
