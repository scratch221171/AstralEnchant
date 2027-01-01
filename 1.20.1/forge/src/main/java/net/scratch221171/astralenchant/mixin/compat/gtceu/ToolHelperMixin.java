package net.scratch221171.astralenchant.mixin.compat.gtceu;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.OverMendingHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** GregTechのツールは{@link ItemStack#hurt}を通らずに耐久値が減る */
@Pseudo
@Mixin(targets = "com.gregtechceu.gtceu.api.item.tool.ToolHelper", remap = false)
public class ToolHelperMixin {
    // 耐久力の計算が終わって、減る量が決まった直後
    @ModifyVariable(
            method = "damageItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;I)V",
            at = @At("STORE"),
            argsOnly = true,
            ordinal = 0)
    private static int astralenchant$consumeExtraDurability(
            int postUnbreakingDamage, @Local(argsOnly = true) ItemStack stack) {
        return OverMendingHandler.consumeExtraDurability(
                stack, ElectrificationHandler.multiplyDirectWear(stack, postUnbreakingDamage));
    }
}
