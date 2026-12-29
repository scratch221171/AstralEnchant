package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.Stack;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.scratch221171.astralenchant.common.init.AEAttributes;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import net.scratch221171.astralenchant.common.util.IFoodDataExtension;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Shadow
    @Nullable protected Stack<DamageContainer> damageContainers;

    @Unique private boolean astralenchant$curseControlsPhysics = false;

    @Inject(method = "tick", at = @At("HEAD"))
    public void forceNoPhysics(CallbackInfo ci) {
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
     * {@link AEEnchantments#REACTIVE_ARMOR} が攻撃のエンチャント貫通を無効化している場合は、ここで軽減を計算する。
     * NeoForgeはこのメソッドの戻り値を使わず、DamageContainerに記録された軽減量を使う。
     */
    @ModifyReturnValue(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"))
    private float astralenchant$applySkippedProtection(float damage, DamageSource source) {
        if (damage <= 0
                || !source.is(DamageTypeTags.BYPASSES_EFFECTS)
                || !source.typeHolder().is(DamageTypeTags.BYPASSES_ENCHANTMENTS)
                || !((IDamageSourceExtension) source).astralenchant$isTagDisabled(DamageTypeTags.BYPASSES_ENCHANTMENTS))
            return damage;

        var self = (LivingEntity) (Object) this;
        if (!(self.level() instanceof ServerLevel level)) return damage;
        float protection = EnchantmentHelper.getDamageProtection(level, self, source);
        if (protection <= 0) return damage;

        float reduced = CombatRules.getDamageAfterMagicAbsorb(damage, protection);
        if (this.damageContainers != null && !this.damageContainers.isEmpty()) {
            this.damageContainers.peek().setReduction(DamageContainer.Reduction.ENCHANTMENTS, damage - reduced);
        }
        return reduced;
    }

    @Inject(method = "onAttributeUpdated", at = @At("TAIL"))
    private void handleOverflowedFoodLevel(Holder<Attribute> attribute, CallbackInfo ci) {
        if (attribute.is(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER) && (Object) this instanceof Player player) {
            var foodData = (IFoodDataExtension) player.getFoodData();
            foodData.astralenchant$setPlayer(player);
            foodData.astralenchant$update();
        }
    }
}
