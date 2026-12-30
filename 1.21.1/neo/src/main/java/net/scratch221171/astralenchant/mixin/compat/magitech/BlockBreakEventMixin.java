package net.scratch221171.astralenchant.mixin.compat.magitech;

import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.scratch221171.astralenchant.common.enchantment.handler.FeatherTouchHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Magitechの道具はドロップを最初から作り直すので、{@link AEEnchantments#FEATHER_TOUCH}が中身を保存したアイテムには触れさせない */
@Pseudo
@Mixin(targets = "net.stln.magitech.feature.tool.trait.event.BlockBreakEvent", remap = false)
public class BlockBreakEventMixin {

    @Inject(method = "blockLooting", at = @At("HEAD"), cancellable = true)
    private static void astralenchant$keepSavedDrop(BlockDropsEvent event, CallbackInfo ci) {
        if (FeatherTouchHandler.hasSavedDrop(event)) ci.cancel();
    }
}
