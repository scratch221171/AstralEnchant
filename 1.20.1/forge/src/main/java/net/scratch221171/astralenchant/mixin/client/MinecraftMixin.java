package net.scratch221171.astralenchant.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.scratch221171.astralenchant.common.enchantment.handler.DistortionHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    @Nullable public HitResult hitResult;

    @Shadow
    public LocalPlayer player;

    /**
     * {@link AEEnchantments#DISTORTION} が付いている場合、
     * 「エンティティに当たっていない」攻撃を視線に一番近いmobへ差し替える。
     * 差し替えは startAttack() の実行中だけに限定し、他modが途中でキャンセルした場合や例外が出た場合も含めて必ず元へ戻す。
     */
    @WrapMethod(method = "startAttack")
    private boolean astralenchant$redirectMissAttack(Operation<Boolean> original) {
        Entity target = DistortionHandler.findRedirectTarget(this.player, this.hitResult);
        if (target == null) return original.call();

        HitResult saved = this.hitResult;
        this.hitResult = new EntityHitResult(target);
        try {
            return original.call();
        } finally {
            this.hitResult = saved;
        }
    }
}
