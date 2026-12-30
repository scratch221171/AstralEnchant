package net.scratch221171.astralenchant.mixin.compat.industrialforegoing;

import com.llamalad7.mixinextras.sugar.Local;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 持ち主のいない菌糸発電機({@link AEEnchantments#FEATHER_TOUCH}がデータを取り出した後など)を壊すと、次にワールドを保存するときに落ちてしまう */
@Pseudo
@Mixin(targets = "com.buuz135.industrial.worlddata.MycelialDataManager", remap = false)
public class MycelialDataManagerMixin {
    @Inject(method = "removeGeneratorInfo", at = @At("HEAD"), cancellable = true)
    private static void astralenchant$skipWithoutOwner(CallbackInfo ci, @Local(argsOnly = true) String owner) {
        if (owner == null) ci.cancel();
    }
}
