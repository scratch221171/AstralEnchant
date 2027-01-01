package net.scratch221171.astralenchant.mixin.compat.oritech;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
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
@Mixin(targets = "rearth.oritech.item.tools.EndericRailgunItem", remap = false)
public class EndericRailgunItemMixin {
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

    // 爆発には撃った人の情報がなく、武器の攻撃として扱えない
    @ModifyExpressionValue(
            method = "use",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/damagesource/DamageSources;lightningBolt()Lnet/minecraft/world/damagesource/DamageSource;"))
    private DamageSource astralenchant$creditExplosion(
            DamageSource source, @Local(argsOnly = true) Player player, @Local(argsOnly = true) InteractionHand hand) {
        if (ElectrificationHandler.getPoweredMultiplier(player.getItemInHand(hand)) <= 1) return source;
        return player.damageSources().source(DamageTypes.LIGHTNING_BOLT, player);
    }
}
