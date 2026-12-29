package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Unique private boolean astralenchant$curseControlsPhysics = false;

    @Inject(method = "tick", at = @At("HEAD"))
    private void astralenchant$forceNoPhysics(CallbackInfo ci) {
        var self = (LivingEntity) (Object) this;
        if (AEUtil.isEquippedWith(AEEnchantments.CURSE_OF_INTANGIBILITY, self)) {
            self.noPhysics = true;
            self.setOnGround(false);
            self.setSwimming(false);
            astralenchant$curseControlsPhysics = true;
        } else if (astralenchant$curseControlsPhysics) {
            self.noPhysics = false;
            astralenchant$curseControlsPhysics = false;
        }
    }

    /**
     * 「エフェクト貫通」も持つ攻撃では、エンチャントによる軽減を計算する前に処理が終わってしまう。
     * {@link AEEnchantments#REACTIVE_ARMOR} が攻撃のエンチャント貫通を無効化している場合は、ここで軽減を計算する
     */
    @ModifyReturnValue(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"))
    private float astralenchant$applySkippedProtection(float damage, DamageSource source) {
        if (damage <= 0
                || !source.is(DamageTypeTags.BYPASSES_EFFECTS)
                || !source.typeHolder().is(DamageTypeTags.BYPASSES_ENCHANTMENTS)
                || !((IDamageSourceExtension) source).astralenchant$isTagDisabled(DamageTypeTags.BYPASSES_ENCHANTMENTS))
            return damage;

        var self = (LivingEntity) (Object) this;
        int protection = EnchantmentHelper.getDamageProtection(self.getArmorSlots(), source);
        return protection <= 0 ? damage : CombatRules.getDamageAfterMagicAbsorb(damage, protection);
    }
}
