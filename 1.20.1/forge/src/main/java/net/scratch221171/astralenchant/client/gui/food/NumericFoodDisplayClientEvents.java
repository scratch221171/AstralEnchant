package net.scratch221171.astralenchant.client.gui.food;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scratch221171.astralenchant.Constants;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = Constants.MODID, value = Dist.CLIENT)
public final class NumericFoodDisplayClientEvents {
    /**
     * 元の満腹度の代わりに数値を描いた後に呼ばれる処理。
     * 1.20.1ではPreをキャンセルするとPostも発生しなくなるため、Postで描画する他のmodにここで描く機会を作る。
     */
    public static @Nullable Consumer<RenderGuiOverlayEvent.Pre> afterRender = null;

    // 他のmodがPreで行う準備(AppleSkinの表示位置の計算など)を妨げないように、最後に置き換える
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderGuiOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (!event.getOverlay().id().equals(VanillaGuiOverlay.FOOD_LEVEL.id())) return;
        if (!NumericFoodDisplayRenderer.shouldRender(Minecraft.getInstance())) return;
        event.setCanceled(true);
        NumericFoodDisplayRenderer.render(event.getGuiGraphics());
        if (afterRender != null) afterRender.accept(event);
    }
}
