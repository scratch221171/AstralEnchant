package net.scratch221171.astralenchant.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.scratch221171.astralenchant.client.enchantment.handler.CurseOfIgnoranceClientHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {

    /** {@link AEEnchantments#CURSE_OF_IGNORANCE}用。ツールチップを独自に描くmodも、多くはこのメソッドの中で描く */
    @WrapMethod(method = "renderTooltipInternal")
    private void astralenchant$drawTooltip(
            Font font,
            List<ClientTooltipComponent> components,
            int x,
            int y,
            ClientTooltipPositioner positioner,
            Operation<Void> original) {
        CurseOfIgnoranceClientHandler.drawTooltip(components, () -> original.call(font, components, x, y, positioner));
    }
}
