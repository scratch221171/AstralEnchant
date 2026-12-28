package net.scratch221171.astralenchant.mixin.compat.client.modonomicon;

import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.client.gui.book.BookContentScreen;
import com.klikli_dev.modonomicon.client.render.page.BookPageRenderer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Style;
import net.scratch221171.astralenchant.client.gui.guide.GuideTextFitter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

// 見た目だけの機能なので、Modonomiconの更新で合わなくなっても起動は止めない(require = 0)
@Mixin(value = BookPageRenderer.class, remap = false)
public abstract class BookPageRendererMixin {
    @Shadow
    protected BookContentScreen parentScreen;

    @Shadow
    protected Font font;

    @WrapOperation(
            method =
                    "renderBookTextHolder(Lnet/minecraft/client/gui/GuiGraphics;Lcom/klikli_dev/modonomicon/book/BookTextHolder;III)V",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lcom/klikli_dev/modonomicon/client/render/page/BookPageRenderer;renderBookTextHolder(Lnet/minecraft/client/gui/GuiGraphics;Lcom/klikli_dev/modonomicon/book/BookTextHolder;Lnet/minecraft/client/gui/Font;III)V"),
            require = 0)
    private void astralenchant$shrinkLongText(
            GuiGraphics guiGraphics,
            BookTextHolder text,
            Font font,
            int x,
            int y,
            int width,
            Operation<Void> original) {
        float scale = GuideTextFitter.getScale(parentScreen.getBook(), text, font, y, width);
        if (scale >= 1) {
            original.call(guiGraphics, text, font, x, y, width);
            return;
        }
        var pose = guiGraphics.pose();
        pose.pushPose();
        pose.translate(x - x * scale, y - y * scale, 0);
        pose.scale(scale, scale, 1);
        original.call(guiGraphics, text, font, x, y, (int) (width / scale));
        pose.popPose();
    }

    // リンクなどの当たり判定も、縮めた文字に合わせる
    @WrapMethod(method = "getClickedComponentStyleAtForTextHolder", require = 0)
    private Style astralenchant$hitShrunkText(
            BookTextHolder text, int x, int y, int width, double mouseX, double mouseY, Operation<Style> original) {
        float scale = GuideTextFitter.getScale(parentScreen.getBook(), text, font, y, width);
        if (scale >= 1) return original.call(text, x, y, width, mouseX, mouseY);
        return original.call(text, x, y, (int) (width / scale), x + (mouseX - x) / scale, y + (mouseY - y) / scale);
    }
}
