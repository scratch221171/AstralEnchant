package net.scratch221171.astralenchant.common.enchantment.handler;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import org.jspecify.annotations.Nullable;

/** バニラの攻撃はクライアントで、Epic Fightの攻撃はサーバーで当たり判定が行われるため、両方から呼ばれる */
public class DistortionHandler {
    /** 下付きのハーフブロックは薄いブロックに含めない */
    private static final double THIN_BLOCK_HEIGHT = 0.5;

    private static final double FEET_CLEARANCE = 0.25;

    public static @Nullable Entity findRedirectTarget(Player player, @Nullable HitResult hitResult) {
        if (hitResult == null || !isRedirectable(player, hitResult)) return null;

        int enchLevel = AEUtil.getEnchantmentLevel(AEEnchantments.DISTORTION, player);
        if (enchLevel <= 0) return null;

        double radAnglePerLevel =
                ServerConfig.EnchantmentSettings.Distortion.ANGLE_PER_LEVEL.getAsDouble() * Math.PI / 180;
        return findTarget(player, enchLevel * radAnglePerLevel);
    }

    /** 独自の当たり判定で攻撃するmod用。誰にも当たらなかったことは、呼び出し側で確認しておく */
    public static @Nullable Entity findRedirectTarget(Player player) {
        // 毎tick呼ばれることがあるので、視線を調べる前に終える
        if (AEUtil.getEnchantmentLevel(AEEnchantments.DISTORTION, player) <= 0) return null;
        return findRedirectTarget(player, player.pick(player.entityInteractionRange(), 1.0F, false));
    }

    /** 普通のブロックは採掘しようとしているかもしれないので、採掘用の道具を持っていないときだけ対象にする */
    private static boolean isRedirectable(Player player, HitResult result) {
        return switch (result.getType()) {
            case MISS -> true;
            case BLOCK -> {
                BlockHitResult blockHit = (BlockHitResult) result;
                BlockState state = player.level().getBlockState(blockHit.getBlockPos());
                VoxelShape shape = state.getCollisionShape(player.level(), blockHit.getBlockPos());
                yield shape.isEmpty()
                        || shape.max(Direction.Axis.Y) < THIN_BLOCK_HEIGHT
                        || !AlmightyHandler.isMiningTool(player.getMainHandItem());
            }
            default -> false;
        };
    }

    private static @Nullable Entity findTarget(Player player, double apexAngle) {

        double range = player.entityInteractionRange();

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
                                && le.getRootVehicle() != player.getRootVehicle()
                                && player.canAttack(le)
                                && !isFriendly(player, le))) {

            Vec3 closestPoint = closestPointOnBoxToRay(eye, look, e.getBoundingBox());

            if (eye.distanceToSqr(closestPoint) > range * range) continue;

            Vec3 dir = closestPoint.subtract(eye).normalize();
            double cos = dir.dot(look);
            if (cos < bestCos) continue;

            // 重いので、角度で候補に残ったものだけ調べる
            if (!canReach(player, eye, closestPoint) && !canReach(player, eye, aboveFeet(closestPoint, e))) continue;

            bestCos = cos;
            best = e;
        }

        return best;
    }

    private static boolean isFriendly(Player player, LivingEntity entity) {
        // 味方のペットも含まれる
        if (player.isAlliedTo(entity) || entity.isAlliedTo(player)) return true;
        // 馬の持ち主はクライアントに届かない。ラクダは野生でも懐いている扱いになる
        if (entity instanceof AbstractHorse horse) {
            return horse instanceof Camel ? horse.isSaddled() : horse.isTamed();
        }
        return entity instanceof OwnableEntity pet
                && pet.getOwnerReference() != null
                && player.getUUID().equals(pet.getOwnerReference().getUUID());
    }

    private static boolean canReach(Player player, Vec3 eye, Vec3 point) {
        return player.level()
                        .clip(new ClipContext(eye, point, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player))
                        .getType()
                != HitResult.Type.BLOCK;
    }

    /** 足元の床や段差に遮られてしまうことがあるので、少し上も調べる */
    private static Vec3 aboveFeet(Vec3 point, Entity entity) {
        double minY = entity.getY() + Math.min(FEET_CLEARANCE, entity.getBbHeight() / 2);
        return point.y >= minY ? point : new Vec3(point.x, minY, point.z);
    }

    private static Vec3 closestPointOnBoxToRay(Vec3 rayOrigin, Vec3 rayDir, AABB box) {

        Vec3 toCenter = box.getCenter().subtract(rayOrigin);
        double t = Math.max(0, toCenter.dot(rayDir));

        Vec3 pointOnRay = rayOrigin.add(rayDir.scale(t));

        double x = Math.clamp(pointOnRay.x, box.minX, box.maxX);
        double y = Math.clamp(pointOnRay.y, box.minY, box.maxY);
        double z = Math.clamp(pointOnRay.z, box.minZ, box.maxZ);

        return new Vec3(x, y, z);
    }
}
