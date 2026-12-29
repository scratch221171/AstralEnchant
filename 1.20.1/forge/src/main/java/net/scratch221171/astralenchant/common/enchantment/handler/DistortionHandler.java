package net.scratch221171.astralenchant.common.enchantment.handler;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import org.jetbrains.annotations.Nullable;

/**
 * {@link AEEnchantments#DISTORTION} による、外れた攻撃の差し替え先を探す。
 * バニラの攻撃はクライアントで、Epic Fightの攻撃はサーバーで当たり判定が行われるため、両方から呼ばれる。
 */
public class DistortionHandler {

    /**
     * 「エンティティに当たっていない」攻撃の差し替え先を返す。差し替えない場合はnull。
     *
     * @param hitResult プレイヤーの視線の先にあるもの
     */
    public static @Nullable Entity findRedirectTarget(Player player, @Nullable HitResult hitResult) {
        if (hitResult == null || !isRedirectable(player, hitResult)) return null;

        int enchLevel = AEUtil.getEnchantmentLevel(AEEnchantments.DISTORTION, player);
        if (enchLevel <= 0) return null;

        double radAnglePerLevel =
                ServerConfig.EnchantmentSettings.Distortion.ANGLE_PER_LEVEL.getAsDouble() * Math.PI / 180;
        return findTarget(player, enchLevel * radAnglePerLevel);
    }

    /** 独自の当たり判定で攻撃するmod用。判定が誰にも当たらなかったことは、呼び出し側で確認しておく */
    public static @Nullable Entity findRedirectTarget(Player player) {
        // 毎tick呼ばれることがあるので、エンチャントが無ければ視線を調べる前に終える
        if (AEUtil.getEnchantmentLevel(AEEnchantments.DISTORTION, player) <= 0) return null;
        return findRedirectTarget(player, player.pick(player.getEntityReach(), 1.0F, false));
    }

    /**
     * リダイレクト対象にしてよいhitResultか判定する。
     * - MISS: 対象なし → リダイレクト可
     * - BLOCK: 当たり判定(衝突形状)を持たない装飾ブロック(草など)のみリダイレクト可。
     *          採掘対象になりうる実体のあるブロックはリダイレクトしない(誤爆防止)。
     * - ENTITY: すでに当たっているので対象外
     */
    private static boolean isRedirectable(Player player, HitResult result) {
        return switch (result.getType()) {
            case MISS -> true;
            case BLOCK -> {
                BlockHitResult blockHit = (BlockHitResult) result;
                BlockState state = player.level().getBlockState(blockHit.getBlockPos());
                yield state.getCollisionShape(player.level(), blockHit.getBlockPos())
                        .isEmpty();
            }
            default -> false;
        };
    }

    private static @Nullable Entity findTarget(Player player, double apexAngle) {

        double range = player.getEntityReach();

        AABB searchBox = player.getBoundingBox().inflate(range);

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();

        double bestCos = Math.cos(Math.min(apexAngle, Math.PI));
        Entity best = null;

        for (Entity e : player.level()
                .getEntities(
                        player,
                        searchBox,
                        entity -> entity instanceof LivingEntity le
                                && le.isAlive()
                                && le.isPickable()
                                && le.isAttackable()
                                && le.getRootVehicle() != player.getRootVehicle() // 自分が乗っているエンティティは除外
                                && player.canAttack(le))) {

            Vec3 closestPoint = closestPointOnBoxToRay(eye, look, e.getBoundingBox());

            // 実距離チェック(AABB探索の対角線誤差対策)
            if (eye.distanceToSqr(closestPoint) > range * range) continue;

            Vec3 dir = closestPoint.subtract(eye).normalize();
            double cos = dir.dot(look);
            if (cos < bestCos) continue;

            // 壁越しに殴れないよう遮蔽物チェック(重いので、角度で候補に残ったものだけ調べる)
            BlockHitResult occlusion = player.level()
                    .clip(new ClipContext(
                            eye, closestPoint, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (occlusion.getType() == HitResult.Type.BLOCK) continue;

            bestCos = cos;
            best = e;
        }

        return best;
    }

    private static Vec3 closestPointOnBoxToRay(Vec3 rayOrigin, Vec3 rayDir, AABB box) {

        Vec3 toCenter = box.getCenter().subtract(rayOrigin);
        double t = Math.max(0, toCenter.dot(rayDir));

        Vec3 pointOnRay = rayOrigin.add(rayDir.scale(t));

        double x = Mth.clamp(pointOnRay.x, box.minX, box.maxX);
        double y = Mth.clamp(pointOnRay.y, box.minY, box.maxY);
        double z = Mth.clamp(pointOnRay.z, box.minZ, box.maxZ);

        return new Vec3(x, y, z);
    }
}
