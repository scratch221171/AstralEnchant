package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scratch221171.astralenchant.common.enchantment.AEEnchantment;
import net.scratch221171.astralenchant.common.enchantment.handler.AffinityHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.CurseOfEnchantmentHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
    @WrapMethod(method = "createResult")
    private void astralenchant$wrapCreateResult(Operation<Void> original) {
        var self = (AnvilMenu) (Object) this;
        var stack = self.getSlot(0).getItem();
        // 1.20.1ではAnvilUpdateEventをキャンセルしても前の完成品が残る。
        // 左のアイテムを直接入れ替えたときに、古い完成品を取り出せないようにする
        if (CurseOfEnchantmentHandler.isCursed(stack)) {
            self.getSlot(self.getResultSlot()).set(ItemStack.EMPTY);
        }
        AffinityHandler.Context.push(stack);
        try {
            original.call();
        } finally {
            AffinityHandler.Context.pop();
        }
    }

    @WrapOperation(
            method = "createResult",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/enchantment/Enchantment;canEnchant(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean astralenchant$allowAnyEnchantment(
            Enchantment enchantment, ItemStack stack, Operation<Boolean> original) {
        return original.call(enchantment, stack) || AffinityHandler.hasAffinity(stack);
    }

    /**
     * 1.20.1の金床のコストはレア度(最大8)で決まるので、このmodのエンチャントだけ1.21と同じコストに直す。
     * このmodのエンチャントはすべてVERY_RARE(8、本なら半分の4)なので、比率を掛けるだけで済む。
     */
    @Expression("? * ?")
    @ModifyExpressionValue(method = "createResult", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 1))
    private int astralenchant$applyAnvilCost(int cost, @Local(ordinal = 0) Enchantment enchantment) {
        return enchantment instanceof AEEnchantment ae ? cost * ae.definition().anvilCost() / 8 : cost;
    }
}
