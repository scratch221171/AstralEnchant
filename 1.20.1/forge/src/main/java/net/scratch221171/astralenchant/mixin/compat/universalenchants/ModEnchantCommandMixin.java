package net.scratch221171.astralenchant.mixin.compat.universalenchants;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Collection;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scratch221171.astralenchant.common.enchantment.handler.AffinityHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Universal Enchantsは/enchantを独自のコマンドに置き換えるので、{@code EnchantCommandMixin}と同じことをそちらにも行う */
@Pseudo
@Mixin(targets = "fuzs.universalenchants.server.commands.ModEnchantCommand", remap = false)
public abstract class ModEnchantCommandMixin {
    @WrapOperation(
            method =
                    "enchant(Lnet/minecraft/commands/CommandSourceStack;Ljava/util/Collection;Lnet/minecraft/core/Holder;I)I",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/enchantment/Enchantment;canEnchant(Lnet/minecraft/world/item/ItemStack;)Z",
                            remap = true))
    private static boolean astralenchant$allowAnyEnchantment(
            Enchantment enchantment, ItemStack stack, Operation<Boolean> original) {
        return original.call(enchantment, stack) || AffinityHandler.hasAffinity(stack);
    }

    @WrapOperation(
            method =
                    "enchant(Lnet/minecraft/commands/CommandSourceStack;Ljava/util/Collection;Lnet/minecraft/core/Holder;I)I",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;isEnchantmentCompatible(Ljava/util/Collection;Lnet/minecraft/world/item/enchantment/Enchantment;)Z",
                            remap = true))
    private static boolean astralenchant$wrapCompatibilityCheck(
            Collection<Enchantment> existing,
            Enchantment candidate,
            Operation<Boolean> original,
            @Local(ordinal = 0) ItemStack stack) {
        AffinityHandler.Context.push(stack);
        try {
            return original.call(existing, candidate);
        } finally {
            AffinityHandler.Context.pop();
        }
    }
}
