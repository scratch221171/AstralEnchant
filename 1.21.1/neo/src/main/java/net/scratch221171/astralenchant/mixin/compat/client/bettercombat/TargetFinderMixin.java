package net.scratch221171.astralenchant.mixin.compat.client.bettercombat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.scratch221171.astralenchant.common.enchantment.handler.DistortionHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Better Combatの武器はMinecraft#startAttackを途中で止め、振り終わりに自前の範囲で相手を探す。
 * 誰もいなかった場合に {@link AEEnchantments#DISTORTION} の対象を加える。
 */
@Pseudo
@Mixin(targets = "net.bettercombat.client.collision.TargetFinder", remap = false)
public class TargetFinderMixin {

    @ModifyReturnValue(method = "findAttackTargets", at = @At("RETURN"))
    private static List<Entity> astralenchant$redirectMissedAttack(List<Entity> targets, Player player) {
        if (!targets.isEmpty()) return targets;
        Entity target = DistortionHandler.findRedirectTarget(player);
        return target == null ? targets : List.of(target);
    }
}
