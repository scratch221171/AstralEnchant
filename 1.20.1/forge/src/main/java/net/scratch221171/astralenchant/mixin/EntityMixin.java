package net.scratch221171.astralenchant.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.scratch221171.astralenchant.common.enchantment.handler.NullificationHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.ReactiveArmorHandler;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    // starveやwitherなどのDamageSourceはDamageSources内で使い回されるため、
    // 前回の判定で付けたタグを必ず消してから、今回の攻撃者と被害者に応じて付け直す
    @Inject(method = "isInvulnerableTo", at = @At("HEAD"))
    private void astralenchant$editDamageTags(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        var self = (Entity) (Object) this;
        ((IDamageSourceExtension) source).astralenchant$clearTagOverrides();
        NullificationHandler.addDamageTag(self, source);
        ReactiveArmorHandler.disableDamageTag(self, source);
    }
}
