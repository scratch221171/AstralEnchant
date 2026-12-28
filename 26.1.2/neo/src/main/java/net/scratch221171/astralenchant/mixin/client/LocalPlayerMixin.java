package net.scratch221171.astralenchant.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.player.LocalPlayer;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {

    @ModifyExpressionValue(
            method = {"modifyInput", "isSlowDueToUsingItem"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"))
    private boolean astralenchant$disableUsingItemSlowdown(boolean isUsingItem) {
        // 毎tick複数回呼ばれるので、エンチャントを調べるのはアイテムを使っている間だけにする
        return isUsingItem && AEUtil.getEnchantmentLevel(AEEnchantments.DEXTERITY, (LocalPlayer) (Object) this) <= 0;
    }
}
