package net.scratch221171.astralenchant.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.client.enchantment.handler.CurseOfIgnoranceClientHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GuiGraphicsExtractor.class)
public class GuiGraphicsExtractorMixin {

    /** {@link AEEnchantments#CURSE_OF_IGNORANCE}用。ツールチップを独自に描くmodも、多くはこのメソッドの中で描く */
    @WrapMethod(
            method =
                    "tooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;Lnet/minecraft/world/item/ItemStack;)V")
    private void astralenchant$drawTooltip(
            Font font,
            List<ClientTooltipComponent> components,
            int x,
            int y,
            ClientTooltipPositioner positioner,
            @Nullable Identifier style,
            ItemStack stack,
            Operation<Void> original) {
        CurseOfIgnoranceClientHandler.drawTooltip(
                components, () -> original.call(font, components, x, y, positioner, style, stack));
    }

    @ModifyVariable(
            method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V",
            at = @At("HEAD"),
            argsOnly = true)
    private FormattedCharSequence astralenchant$hideAddedText(FormattedCharSequence text) {
        return CurseOfIgnoranceClientHandler.hideAddedText(text);
    }
}
