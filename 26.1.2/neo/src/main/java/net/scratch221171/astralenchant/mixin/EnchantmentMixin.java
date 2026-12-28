package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scratch221171.astralenchant.common.enchantment.handler.AffinityHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Enchantment.class)
public class EnchantmentMixin {

    @ModifyReturnValue(method = "areCompatible", at = @At("RETURN"))
    private static boolean astralenchant$bypass(boolean original) {
        return original || AffinityHandler.Context.isActive();
    }
}
