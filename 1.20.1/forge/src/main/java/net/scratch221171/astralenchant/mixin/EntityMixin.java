package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.scratch221171.astralenchant.common.enchantment.handler.ReactiveArmorHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.ReprisalHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    // starveやwitherなどのDamageSourceはDamageSources内で使い回されるため、
    // 前回の判定で付けたタグを必ず消してから、今回の攻撃者と被害者に応じて付け直す
    @Inject(method = "isInvulnerableTo", at = @At("HEAD"))
    private void astralenchant$editDamageTags(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        var self = (Entity) (Object) this;
        ((IDamageSourceExtension) source).astralenchant$clearTagOverrides();
        ReactiveArmorHandler.disableDamageTag(self, source);
        ReprisalHandler.disableProjectileTag(self, source);
    }

    /** 狭い所で匍匐になるのを防ぐ */
    @ModifyReturnValue(method = "canEnterPose", at = @At("RETURN"))
    private boolean astralenchant$ignoreBlocks(boolean fits) {
        var self = (Entity) (Object) this;
        return fits
                || self.noPhysics
                        && self instanceof Player player
                        && AEUtil.isEquippedWith(AEEnchantments.CURSE_OF_INTANGIBILITY, player);
    }

    /** 火炎耐性などで短くなる前の長さを記録する */
    @Inject(method = "setSecondsOnFire", at = @At("HEAD"))
    private void astralenchant$recordFire(int seconds, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) ReprisalHandler.recordFire(player, seconds * 20);
    }
}
