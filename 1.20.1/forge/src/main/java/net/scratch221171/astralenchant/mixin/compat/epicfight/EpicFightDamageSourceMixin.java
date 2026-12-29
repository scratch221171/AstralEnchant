package net.scratch221171.astralenchant.mixin.compat.epicfight;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Epic Fightは処刑などの攻撃で、DamageSource#isを上書きして独自にタグ(防具貫通など)を足す。
 * {@link AEEnchantments#REACTIVE_ARMOR} が無効化したタグは、そちらでも無効にする。
 */
@Pseudo
@Mixin(targets = "yesman.epicfight.world.damagesource.EpicFightDamageSource", remap = false)
public class EpicFightDamageSourceMixin {

    // 配布されているjarではSRG名、開発環境では元の名前になっている
    @ModifyReturnValue(
            method = {"is", "m_269533_"},
            at = @At("RETURN"))
    private boolean astralenchant$applyDisabledTag(boolean original, TagKey<DamageType> tag) {
        return original && !((IDamageSourceExtension) this).astralenchant$isTagDisabled(tag);
    }
}
