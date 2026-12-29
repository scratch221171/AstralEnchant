package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scratch221171.astralenchant.common.enchantment.handler.AffinityHandler;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Enchantment.class)
public class EnchantmentMixin {
    // 戻り値を書き換える他modがいても最後に判定できるように、メソッド全体を包む
    @WrapMethod(method = "isCompatibleWith")
    private boolean astralenchant$bypass(Enchantment other, Operation<Boolean> original) {
        return AffinityHandler.Context.isActive() || original.call(other);
    }
}
