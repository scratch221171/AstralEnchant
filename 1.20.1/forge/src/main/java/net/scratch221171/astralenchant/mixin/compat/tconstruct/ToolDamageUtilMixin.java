package net.scratch221171.astralenchant.mixin.compat.tconstruct;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.OverMendingHandler;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Tinkers' Constructのツールは{@link ItemStack#hurt}を通らずに耐久値が減る */
@Pseudo
@Mixin(targets = "slimeknights.tconstruct.library.tools.helper.ToolDamageUtil", remap = false)
public class ToolDamageUtilMixin {
    @ModifyVariable(method = "directDamage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static int astralenchant$consumeExtraDurability(
            int amount,
            @Local(argsOnly = true) @Nullable LivingEntity entity,
            @Local(argsOnly = true) @Nullable ItemStack stack) {
        if (stack == null || entity instanceof Player player && player.getAbilities().instabuild) return amount;
        return OverMendingHandler.consumeExtraDurability(
                stack, ElectrificationHandler.multiplyDirectWear(stack, amount));
    }
}
