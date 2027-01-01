package net.scratch221171.astralenchant.client.item.renderer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;

final class ItemBar {
    private ItemBar() {}

    static void render(GuiGraphics guiGraphics, int x, int y, int width, int color) {
        guiGraphics.flush();
        guiGraphics.pose().pushPose();
        // ImmediatelyFastはHUDでは奥行きを調べて描くので、本来のバーと同じ描き方で手前に描く
        guiGraphics.pose().translate(0F, 0F, 200F);
        guiGraphics.fill(RenderType.gui(), x, y, x + 13, y + 2, 0xFF303030);
        guiGraphics.fill(RenderType.gui(), x, y, x + width, y + 1, color);
        guiGraphics.pose().popPose();
    }
}
