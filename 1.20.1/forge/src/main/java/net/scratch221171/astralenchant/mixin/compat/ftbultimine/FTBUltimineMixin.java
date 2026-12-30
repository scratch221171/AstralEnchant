package net.scratch221171.astralenchant.mixin.compat.ftbultimine;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.scratch221171.astralenchant.common.enchantment.handler.AlmightyHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** FTB Ultimineは破壊できないブロックを一括破壊の対象から外すので、{@link AEEnchantments#ALMIGHTY}で壊せる場合の硬さを伝える */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbultimine.FTBUltimine", remap = false)
public class FTBUltimineMixin {

    @WrapOperation(
            method = "blockBroken",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/block/state/BlockState;getDestroySpeed(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F",
                            remap = true))
    private float astralenchant$breakUnbreakable(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Operation<Float> original,
            @Local(argsOnly = true) ServerPlayer player) {
        return AlmightyHandler.modifyDestroySpeed(original.call(state, level, pos), state, player.getMainHandItem());
    }
}
