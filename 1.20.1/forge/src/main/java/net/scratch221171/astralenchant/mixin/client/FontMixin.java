package net.scratch221171.astralenchant.mixin.client;

import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
import net.scratch221171.astralenchant.client.enchantment.handler.CurseOfIgnoranceClientHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** {@link AEEnchantments#CURSE_OF_IGNORANCE}用。他modがツールチップに直接書き足す文字も読めなくする */
@Mixin(Font.class)
public class FontMixin {

    @ModifyVariable(
            method =
                    "drawInBatch(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)I",
            at = @At("HEAD"),
            argsOnly = true)
    private String astralenchant$hideAddedText(String text) {
        return CurseOfIgnoranceClientHandler.hideAddedText(text);
    }

    @ModifyVariable(
            method =
                    "drawInBatch(Lnet/minecraft/util/FormattedCharSequence;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I",
            at = @At("HEAD"),
            argsOnly = true)
    private FormattedCharSequence astralenchant$hideAddedText(FormattedCharSequence text) {
        return CurseOfIgnoranceClientHandler.hideAddedText(text);
    }
}
