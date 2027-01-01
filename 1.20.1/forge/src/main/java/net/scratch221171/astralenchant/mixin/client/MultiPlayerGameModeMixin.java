package net.scratch221171.astralenchant.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {
    /** 残量が変わっても、採掘を最初からやり直さないようにする */
    @WrapOperation(
            method = "sameDestroyTarget",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/ItemStack;shouldCauseBlockBreakReset(Lnet/minecraft/world/item/ItemStack;)Z",
                            remap = false))
    private boolean astralenchant$ignoreStoredEnergy(ItemStack mining, ItemStack held, Operation<Boolean> original) {
        return original.call(mining, ElectrificationHandler.withEnergyOf(held, mining));
    }
}
