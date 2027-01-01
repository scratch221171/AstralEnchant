package net.scratch221171.astralenchant.mixin.compat.oritech;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Oritechのレールガンは、通常の採掘の処理を通らずにブロックを壊す */
@Pseudo
@Mixin(targets = "rearth.oritech.item.tools.PortableLaserItem", remap = false)
public class PortableLaserItemMixin {
    // 当てた電力を増やすと機械に送る電力まで増えるので、壊すのに必要な量を減らす
    @ModifyExpressionValue(
            method = "processBlockBreaking",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;sqrt(D)D"))
    private static double astralenchant$mineFaster(double required, @Local(argsOnly = true) ItemStack tool) {
        return required / ElectrificationHandler.getPoweredMultiplier(tool);
    }

    @Inject(method = "finishBlockBreaking", at = @At("HEAD"))
    private static void astralenchant$payForBlock(
            CallbackInfo ci, @Local(argsOnly = true) Player player, @Local(argsOnly = true) ItemStack tool) {
        ElectrificationHandler.payForBlock(tool, player);
    }
}
