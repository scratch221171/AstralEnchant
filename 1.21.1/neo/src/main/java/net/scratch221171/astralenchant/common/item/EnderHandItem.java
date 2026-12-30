package net.scratch221171.astralenchant.common.item;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.EventHooks;
import net.scratch221171.astralenchant.config.ServerConfig;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class EnderHandItem extends AEItem {
    /** 普通はその前に、読み込まれている範囲の端で止まる */
    private static final double MAX_REACH = 4096;

    private static final double STEP = 0.25;

    /** 床や壁に触れているだけで「埋まっている」とされないための余裕 */
    private static final double MARGIN = 1.0E-4;

    private static final byte TELEPORT_PARTICLES = 46;

    public EnderHandItem(Properties properties, @Nullable String descKey, @Nullable Style style) {
        super(properties, descKey, style);
    }

    @Override
    public @NonNull InteractionResultHolder<ItemStack> use(
            @NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 移動できるかどうかはサーバーが決める。クライアントでPASSを返すと、左手のアイテムまで使われてしまう
        if (!(player instanceof ServerPlayer serverPlayer) || player instanceof FakePlayer) {
            return InteractionResultHolder.consume(stack);
        }

        Vec3 destination = player.isShiftKeyDown() ? findSpaceBehind(serverPlayer) : findSpaceInFront(serverPlayer);
        if (destination == null) return InteractionResultHolder.fail(stack);

        int cost = getCost(player, destination);
        var food = player.getFoodData();
        float remaining = food.getFoodLevel() + food.getSaturationLevel() - cost;
        if (remaining < 0) {
            player.displayClientMessage(Component.translatable(getDescriptionId() + ".too_hungry"), true);
            return InteractionResultHolder.fail(stack);
        }

        var event = EventHooks.onEnderTeleport(player, destination.x, destination.y, destination.z);
        if (event.isCanceled()) return InteractionResultHolder.fail(stack);
        teleport(serverPlayer, event.getTarget());

        if (cost > 0) {
            int foodLevel = Math.min(food.getFoodLevel(), (int) remaining);
            food.setFoodLevel(foodLevel);
            food.setSaturation(remaining - foodLevel);
        }
        int cooldown = ServerConfig.ItemSettings.EnderHand.COOLDOWN_TICKS.getAsInt();
        if (cooldown > 0) player.getCooldowns().addCooldown(this, cooldown);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.success(stack);
    }

    private static int getCost(Player player, Vec3 destination) {
        if (player.getAbilities().instabuild) return 0;
        return (int) Math.ceil(destination.distanceTo(player.position())
                / ServerConfig.ItemSettings.EnderHand.BLOCKS_PER_FOOD.getAsDouble());
    }

    private static void teleport(ServerPlayer player, Vec3 destination) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.position();
        player.stopRiding();
        player.teleportTo(level, destination.x, destination.y, destination.z, player.getYRot(), player.getXRot());
        player.resetFallDistance();
        for (Vec3 pos : List.of(origin, destination)) {
            level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS);
        }
        level.broadcastEntityEvent(player, TELEPORT_PARTICLES);
        level.gameEvent(GameEvent.TELEPORT, origin, GameEvent.Context.of(player));
    }

    /** 上に立てない高い壁なら、その手前 */
    private static @Nullable Vec3 findSpaceInFront(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockHitResult hit = findBlockInSight(player);
        if (hit == null) return null;

        Direction side = hit.getDirection();
        Vec3 point = hit.getLocation();
        List<Vec3> candidates = new ArrayList<>();
        if (side == Direction.UP) {
            candidates.add(point);
        } else {
            BlockPos pos = hit.getBlockPos();
            var shape = level.getBlockState(pos).getCollisionShape(level, pos);
            if (!shape.isEmpty()) {
                candidates.add(Vec3.atBottomCenterOf(pos).add(0, shape.max(Direction.Axis.Y), 0));
            }
            double distance = player.getBbWidth() / 2 + 0.01;
            double x = point.x + side.getStepX() * distance;
            double y = side == Direction.DOWN
                    ? point.y - player.getDimensions(Pose.STANDING).height() - 0.01
                    : point.y;
            double z = point.z + side.getStepZ() * distance;
            candidates.add(new Vec3(x, Math.floor(y), z));
            candidates.add(new Vec3(x, y, z));
        }
        for (Vec3 candidate : candidates) {
            if (canStandAt(player, candidate)) return candidate;
        }
        return null;
    }

    private static @Nullable Vec3 findSpaceBehind(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockHitResult hit = findBlockInSight(player);
        if (hit == null) return null;

        Vec3 eye = player.getEyePosition();
        Vec3 direction = player.getLookAngle();
        double eyeHeight = player.getEyeHeight(Pose.STANDING);
        BlockPos current = null;
        boolean isOpen = false;
        boolean passedWall = false;
        for (double distance = hit.getLocation().distanceTo(eye) + 0.05; distance < MAX_REACH; distance += STEP) {
            Vec3 point = eye.add(direction.scale(distance));
            BlockPos pos = BlockPos.containing(point);
            if (!pos.equals(current)) {
                current = pos;
                var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
                if (chunk == null) return null;
                isOpen = chunk.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
                passedWall |= !isOpen;
            }
            if (!isOpen || !passedWall) continue;

            double feet = point.y - eyeHeight;
            for (double y : new double[] {feet, Math.ceil(feet - 1.0E-3), Math.floor(point.y)}) {
                Vec3 candidate = new Vec3(point.x, y, point.z);
                // 壁の隙間から見えている場所は、まだ「向こう側」ではない
                if (canStandAt(player, candidate) && findBlock(player, eye, candidate.add(0, 0.9, 0), false) != null) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private static @Nullable BlockHitResult findBlockInSight(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        boolean inFluid =
                !player.level().getFluidState(BlockPos.containing(eye)).isEmpty();
        return findBlock(player, eye, eye.add(player.getLookAngle().scale(MAX_REACH)), !inFluid);
    }

    /** {@link Level#clip}と違い、読み込まれていないチャンクは読み込まずに諦める */
    private static @Nullable BlockHitResult findBlock(ServerPlayer player, Vec3 from, Vec3 to, boolean hitFluids) {
        ServerLevel level = player.serverLevel();
        BlockHitResult hit = BlockGetter.traverseBlocks(
                from,
                to,
                new ClipContext(
                        from,
                        to,
                        ClipContext.Block.COLLIDER,
                        hitFluids ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE,
                        player),
                (context, pos) -> {
                    var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
                    boolean leftWorld = pos.getY() >= level.getMaxBuildHeight() && to.y >= from.y
                            || pos.getY() < level.getMinBuildHeight() && to.y <= from.y;
                    if (chunk == null || leftWorld) return BlockHitResult.miss(to, Direction.UP, pos);

                    var state = chunk.getBlockState(pos);
                    if (state.isAir()) return null;
                    var block = level.clipWithInteractionOverride(
                            from, to, pos, context.getBlockShape(state, level, pos), state);
                    var fluid = context.getFluidShape(state.getFluidState(), level, pos)
                            .clip(from, to, pos);
                    if (block == null || fluid == null) return block == null ? fluid : block;
                    return block.getLocation().distanceToSqr(from)
                                    <= fluid.getLocation().distanceToSqr(from)
                            ? block
                            : fluid;
                },
                context -> null);
        return hit == null || hit.getType() == HitResult.Type.MISS ? null : hit;
    }

    private static boolean canStandAt(ServerPlayer player, Vec3 pos) {
        ServerLevel level = player.serverLevel();
        var box = player.getDimensions(Pose.STANDING).makeBoundingBox(pos).deflate(MARGIN);
        return level.hasChunkAt(BlockPos.containing(pos))
                && level.getWorldBorder().isWithinBounds(box)
                && level.noCollision(player, box);
    }
}
