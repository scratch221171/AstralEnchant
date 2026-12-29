package net.scratch221171.astralenchant.mixin.compat.epicfight;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.entity.PartEntity;
import net.scratch221171.astralenchant.common.enchantment.handler.DistortionHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Epic Fightの戦闘モードの攻撃はMinecraft#startAttackを通らず、サーバーが武器の軌道に触れた相手を数tickに渡って調べる。
 * 最後まで誰にも触れなかった場合に {@link AEEnchantments#DISTORTION} の対象を加える。
 */
@Pseudo
@Mixin(targets = "yesman.epicfight.api.animation.types.AttackAnimation", remap = false)
public class AttackAnimationMixin {

    /** 今の一振りで、すでに誰かに触れたプレイヤー。アニメーションは全員で共有されるため、ここで区別する */
    @Unique private static final Set<LivingEntity> astralenchant$CONNECTED = Collections.newSetFromMap(new WeakHashMap<>());

    @ModifyExpressionValue(
            method = "hurtCollidingEntities",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lyesman/epicfight/api/animation/types/AttackAnimation$Phase;getCollidingEntities(Lyesman/epicfight/world/capabilities/entitypatch/LivingEntityPatch;Lyesman/epicfight/api/animation/types/AttackAnimation;FFF)Ljava/util/List;"))
    private List<Entity> astralenchant$redirectMissedAttack(
            List<Entity> colliding,
            @Coerce Object entityPatch,
            float prevElapsedTime,
            float elapsedTime,
            @Coerce Object prevState,
            @Coerce Object state,
            @Local(ordinal = 0) LivingEntity attacker) {
        if (!(attacker instanceof ServerPlayer player)) return colliding;
        if (!(prevState instanceof EntityStateAccessor prev) || !(state instanceof EntityStateAccessor current)) {
            return colliding;
        }

        if (!prev.astralenchant$attacking()) astralenchant$CONNECTED.remove(player);
        // 落ちているアイテムなど、攻撃できないものにも触れるので除いて考える
        if (colliding.stream()
                .anyMatch(entity -> (entity instanceof LivingEntity || entity instanceof PartEntity<?>)
                        && entity != player
                        && entity.isAlive())) {
            astralenchant$CONNECTED.add(player);
        }
        // 攻撃判定が続いている間は、まだこれから当たるかもしれない
        if (current.astralenchant$attacking() || astralenchant$CONNECTED.remove(player)) return colliding;

        Entity target = DistortionHandler.findRedirectTarget(player);
        return target == null ? colliding : List.of(target);
    }
}
