package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.OverMendingHandler;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = EnchantmentHelper.class, priority = 1500)
public abstract class EnchantmentHelperMixin {

    /**
     * {@link ItemStack}を通さず、直接これを呼んで耐久値を減らすmodの道具がある。
     * 途中で値を返して抜けるmod(Apotheosisなど)があるので、メソッド全体を包む
     */
    @WrapMethod(method = "processDurabilityChange")
    private static int astralenchant$consumeExtraDurability(
            ServerLevel level, ItemStack stack, int amount, Operation<Integer> original) {
        int wear = ElectrificationHandler.multiplyDirectWear(stack, amount);
        return OverMendingHandler.consumeExtraDurability(stack, original.call(level, stack, wear));
    }
}
