package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.Stack;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.ReprisalHandler;
import net.scratch221171.astralenchant.common.entity.Familiar;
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
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Shadow
    @Nullable protected Stack<DamageContainer> damageContainers;

    @Unique private boolean astralenchant$intangible = false;

    /** 呪いが無かった場合の{@code noPhysics} */
    @Unique private boolean astralenchant$ownNoPhysics = false;

    @Inject(method = "tick", at = @At("HEAD"))
    private void astralenchant$forceNoPhysics(CallbackInfo ci) {
        var self = (LivingEntity) (Object) this;
        astralenchant$intangible = AEUtil.isEquippedWith(AEEnchantments.CURSE_OF_INTANGIBILITY, self);
        if (!astralenchant$intangible) return;

        astralenchant$ownNoPhysics = self.noPhysics;
        self.noPhysics = true;
        self.setOnGround(false);
        self.setSwimming(false);
    }

    /**
     * もともとすり抜けるモブや、他modがすり抜けさせているモブを、呪いが外れたときに止めてしまわないよう、毎tick元に戻しておく。
     * プレイヤーのものは、毎tickの初めに必ず決め直されるので戻さなくてよい(tickの外でも移動の検証などに使われる)。
     */
    @Inject(method = "tick", at = @At("RETURN"))
    private void astralenchant$restoreNoPhysics(CallbackInfo ci) {
        var self = (LivingEntity) (Object) this;
        if (!astralenchant$intangible || self instanceof Player) return;
        // tickの間に他からfalseにされていた場合は、それに従う
        if (self.noPhysics) self.noPhysics = astralenchant$ownNoPhysics;
    }

    /** 他のエンティティのtickで押されるときには、{@code noPhysics}が元に戻っている */
    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void astralenchant$preventPush(Entity entity, CallbackInfo ci) {
        if (astralenchant$intangible) ci.cancel();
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

    /** 擬写で返すダメージにも含まれるよう、元のダメージとして記録される前に掛ける */
    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float astralenchant$multiplyDamage(float damage, ServerLevel level, DamageSource source) {
        return ElectrificationHandler.multiplyDamage((LivingEntity) (Object) this, source, damage);
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"))
    private void astralenchant$startHurtingArmor(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        if (!((LivingEntity) (Object) this).level().isClientSide()) ElectrificationHandler.startHurtingArmor();
    }

    @Inject(method = "onAttributeUpdated", at = @At("TAIL"))
    private void handleOverflowedFoodLevel(Holder<Attribute> attribute, CallbackInfo ci) {
        if (attribute.is(AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER) && (Object) this instanceof Player player) {
            var foodData = (IFoodDataExtension) player.getFoodData();
            foodData.astralenchant$setPlayer(player);
            foodData.astralenchant$update();
        }
    }

    /** {@code setTarget}を止めるだけだと、ゴーレムが近くの使い魔を選び続けて、本物の敵を狙わなくなる */
    @ModifyReturnValue(method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("RETURN"))
    private boolean astralenchant$ignoreFamiliar(boolean canAttack, LivingEntity target) {
        return canAttack && !Familiar.isIgnoredBy((LivingEntity) (Object) this, target);
    }

    @Inject(method = "tickEffects", at = @At("HEAD"))
    private void astralenchant$startTickingEffects(CallbackInfo ci) {
        if (!((LivingEntity) (Object) this).level().isClientSide()) ReprisalHandler.setTickingEffects(true);
    }

    @Inject(method = "tickEffects", at = @At("RETURN"))
    private void astralenchant$stopTickingEffects(CallbackInfo ci) {
        if (!((LivingEntity) (Object) this).level().isClientSide()) ReprisalHandler.setTickingEffects(false);
    }

    /** 火炎耐性などで短くなる前の長さを記録する */
    @Inject(method = "igniteForTicks", at = @At("HEAD"))
    private void astralenchant$recordFire(int ticks, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) ReprisalHandler.recordFire(player, ticks);
    }
}
