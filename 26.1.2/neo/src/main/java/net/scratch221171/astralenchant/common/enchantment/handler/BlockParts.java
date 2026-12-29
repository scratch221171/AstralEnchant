package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * ドアやベッドのように、同じブロックがいくつか組み合わさって一つのものになっているときの、すべての部品。
 * 部品の区別に使うプロパティはmodごとに違うので、「隣が消えたら自分も消えるか」をブロック自身に答えさせて調べる。
 *
 * @param states 部品の位置と状態。1ブロックだけのものなら、そのブロックだけが入る
 * @param main アイテムから置かれる部品の位置。残りの部品はこれを基準に置かれるので、アイテムのデータもここに戻る
 */
record BlockParts(Map<BlockPos, BlockState> states, BlockPos main) {
    private static final int MAX_PARTS = 64;
    private static final int SKY_MARGIN = 8;

    static BlockParts find(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        var states = new LinkedHashMap<BlockPos, BlockState>();
        var roles = new HashSet<Property<?>>();
        states.put(pos, state);
        var queue = new ArrayDeque<>(states.keySet());
        while (!queue.isEmpty() && states.size() < MAX_PARTS) {
            var from = queue.remove();
            var fromState = states.get(from);
            for (var direction : Direction.values()) {
                var to = from.relative(direction);
                if (states.containsKey(to) || !level.isLoaded(to)) continue;
                var toState = level.getBlockState(to);
                // 状態まで同じなら、部品ではなく別々に置かれたもの
                if (!toState.is(state.getBlock()) || toState == fromState) continue;
                if (isOtherHalf(fromState, toState, direction)) {
                    roles.add(BlockStateProperties.DOUBLE_BLOCK_HALF);
                } else if (areLinked(fromState, toState, level, from, to, direction)) {
                    addRoles(roles, fromState, toState, level, from, direction);
                } else {
                    continue;
                }
                states.put(to, toState);
                queue.add(to);
            }
        }
        if (states.size() == 1) return new BlockParts(states, pos);
        return new BlockParts(states, findMain(states, roles, level, pos, player));
    }

    /** 同じブロックで状態の違うものが、隣り合ってつながっている範囲。別々に置かれたものも含む */
    static Map<BlockPos, BlockState> findConnected(BlockState state, ServerLevel level, BlockPos pos) {
        var states = new LinkedHashMap<BlockPos, BlockState>();
        states.put(pos, state);
        var queue = new ArrayDeque<>(states.keySet());
        while (!queue.isEmpty() && states.size() < MAX_PARTS) {
            var from = queue.remove();
            for (var direction : Direction.values()) {
                var to = from.relative(direction);
                if (states.containsKey(to) || !level.isLoaded(to)) continue;
                var toState = level.getBlockState(to);
                if (!toState.is(state.getBlock()) || toState == states.get(from)) continue;
                states.put(to, toState);
                queue.add(to);
            }
        }
        return states;
    }

    /** 部品だと分かっているものを見比べて、部品の区別に使われているプロパティを探す */
    static List<Property<?>> findRoles(Collection<BlockState> states) {
        var first = states.iterator().next();
        return first.getProperties().stream()
                .filter(property -> property != BlockStateProperties.WATERLOGGED)
                .filter(property -> states.stream()
                        .anyMatch(state -> !state.getValue(property).equals(first.getValue(property))))
                .toList();
    }

    /** アイテムから置かれる部品の位置。見分けられなければ、壊された部品の位置を返す */
    static BlockPos findMain(
            Map<BlockPos, BlockState> states,
            Collection<Property<?>> roles,
            ServerLevel level,
            BlockPos pos,
            Player player) {
        var placed = getPlacedState(states.get(pos).getBlock(), level, pos, player);
        return states.entrySet().stream()
                .filter(part -> roles.stream()
                        .allMatch(role -> part.getValue().getValue(role).equals(placed.getValue(role))))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(pos);
    }

    /** アイテムから置いたときの状態を、ブロック自身に答えさせる */
    private static BlockState getPlacedState(Block block, ServerLevel level, BlockPos pos, Player player) {
        // すべての部品を並べる場所がないと置けないブロックが多いので、何もない上空に置くつもりで調べる
        var sky = ChunkPos.containing(pos).getMiddleBlockPosition(level.getMaxY() - SKY_MARGIN);
        var hitResult = new BlockHitResult(Vec3.atCenterOf(sky), Direction.UP, sky, false);
        var placed = block.getStateForPlacement(
                new BlockPlaceContext(player, InteractionHand.MAIN_HAND, new ItemStack(block), hitResult));
        return placed != null && placed.is(block) ? placed : block.defaultBlockState();
    }

    /** 上下2段のブロックには、下のareLinkedでは分からない独自の方法で連動するものもあるので、プロパティで見分ける */
    private static boolean isOtherHalf(BlockState state, BlockState neighbor, Direction direction) {
        var property = BlockStateProperties.DOUBLE_BLOCK_HALF;
        if (!state.hasProperty(property)) return false;
        var half = state.getValue(property);
        return half != neighbor.getValue(property)
                && direction == (half == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN);
    }

    /** 片方が消えたらもう片方も消えるかどうか。吊り看板のように一方がぶら下がっているだけのものを除くため、両方向で確かめる */
    private static boolean areLinked(
            BlockState state,
            BlockState neighbor,
            ServerLevel level,
            BlockPos pos,
            BlockPos neighborPos,
            Direction direction) {
        var air = Blocks.AIR.defaultBlockState();
        return breaksNextTo(air, neighbor, level, neighborPos, direction.getOpposite())
                && breaksNextTo(air, state, level, pos, direction);
    }

    /** 隣がneighborになったとき、このブロックが壊れるかどうか */
    private static boolean breaksNextTo(
            BlockState neighbor, BlockState state, ServerLevel level, BlockPos pos, Direction direction) {
        return state.updateShape(level, level, pos, direction, pos.relative(direction), neighbor, level.getRandom())
                .isAir();
    }

    /** 部品の区別に使われているプロパティ(上下など)を探す。水没状態のように、たまたま違うだけのものは含めない */
    private static void addRoles(
            Set<Property<?>> roles,
            BlockState state,
            BlockState neighbor,
            ServerLevel level,
            BlockPos pos,
            Direction direction) {
        var differing = state.getProperties().stream()
                .filter(property -> !neighbor.getValue(property).equals(state.getValue(property)))
                .toList();
        var linking = differing.stream()
                .filter(property -> breaksNextTo(copyValue(property, state, neighbor), state, level, pos, direction))
                .toList();
        roles.addAll(linking.isEmpty() ? differing : linking);
    }

    private static <T extends Comparable<T>> BlockState copyValue(
            Property<T> property, BlockState from, BlockState to) {
        return to.setValue(property, from.getValue(property));
    }
}
