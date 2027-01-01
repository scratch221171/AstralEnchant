package net.scratch221171.astralenchant.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    /** 充電している間、持ち替えの動きが繰り返されないようにする */
    @WrapOperation(
            method = "tick",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/ItemStack;matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean astralenchant$ignoreStoredEnergy(ItemStack shown, ItemStack held, Operation<Boolean> original) {
        return original.call(shown, ElectrificationHandler.withEnergyOf(held, shown));
    }
}
