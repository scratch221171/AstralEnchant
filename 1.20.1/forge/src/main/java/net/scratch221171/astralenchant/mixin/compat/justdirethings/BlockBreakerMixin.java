package net.scratch221171.astralenchant.mixin.compat.justdirethings;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.scratch221171.astralenchant.common.enchantment.handler.AlmightyHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Just Dire Thingsの採掘機は破壊できないブロックを対象から外すので、中のツールの{@link AEEnchantments#ALMIGHTY}で壊せる場合の硬さを伝える */
@Pseudo
@Mixin(targets = "com.direwolf20.justdirethings.common.blockentities.BlockBreakerT1BE", remap = false)
public abstract class BlockBreakerMixin {

    @Shadow
    public abstract ItemStack getTool();

    @WrapOperation(
            method = {"isBlockValid", "getDestroyProgress"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/level/block/state/BlockState;getDestroySpeed(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F",
                            remap = true))
    private float astralenchant$breakUnbreakable(
            BlockState state, BlockGetter level, BlockPos pos, Operation<Float> original) {
        float hardness = original.call(state, level, pos);
        return hardness < 0 ? AlmightyHandler.modifyDestroySpeed(hardness, state, getTool()) : hardness;
    }
}
