package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jetbrains.annotations.Nullable;

public class FeatherTouchHandler {
    private static final String ITEMS_KEY = "Items";
    private static final String FORGE_CAPS_KEY = "ForgeCaps";
    private static final double OWN_DROP_RANGE = 1.5;
    private static final int MACHINE_RANGE = 5;
    /** 回収中のブロック。複数の部品でできている場合は、すべての部品の位置に同じものを入れる */
    private static final Map<Key, CachedDrop> CACHE = new HashMap<>();
    /** このtickにフェザータッチで壊されたブロック */
    private static final List<Broken> BROKEN = new ArrayList<>();
    /** このtickにドロップの処理が行われた位置 */
    private static final Set<Key> DROPPED = new HashSet<>();
    /** 通常のドロップの処理中かどうか。ブロックが自分で落としたアイテムと区別するために覚えておく */
    private static boolean isDroppingNormally;

    public static void createStack(BlockEvent.BreakEvent event) {
        var player = event.getPlayer();
        if (!(player.level() instanceof ServerLevel level)) return;
        if (AEUtil.getEnchantmentLevel(AEEnchantments.FEATHER_TOUCH, player.getMainHandItem()) <= 0) return;

        var pos = event.getPos().immutable();
        var state = event.getState();
        if (state.is(AETags.Blocks.FEATHER_TOUCH_IGNORED)) return;
        // クリエイティブや適正ツールでない場合はドロップの処理まで進まない。
        // ここで止めないと、下のsetRemoved()によって中身ごと消滅する
        if (player.getAbilities().instabuild || !state.canHarvestBlock(level, pos, player)) return;

        // まとめて壊すmodなどで同じものに二度イベントが来ても、取り出した後の空のデータで上書きしない
        var saved = CACHE.get(new Key(level.dimension(), pos));
        if (saved != null && saved.hasBlockEntity() && saved.dropped().isFalse() && state.is(saved.block())) {
            // まだ壊れていないので、ここまでに出たアイテムは周りの別のブロックのもの
            saved.ownDrops().clear();
            return;
        }

        var machine = findMachine(state, level, pos, player);
        BROKEN.add(new Broken(level.dimension(), pos, machine == null ? state.getBlock() : machine, player));
        // 補助ブロックには触れず、本体が一緒に壊れてドロップするときに保存する
        // 1.20.1の経験値はドロップとは別に、このイベントの値で決まる
        if (machine == null && saveDrop(state, level, pos, player)) event.setExpToDrop(0);
    }

    /**
     * ブロックをアイテムに保存する。複数の部品でできたものは、どこを壊しても、アイテムから置かれる部品を保存する
     *
     * @return 保存できたかどうか
     */
    private static boolean saveDrop(BlockState brokenState, ServerLevel level, BlockPos brokenPos, Player player) {
        var parts = BlockParts.find(brokenState, level, brokenPos, player);
        var pos = parts.main();
        var state = parts.states().get(pos);

        ItemStack stack;
        boolean hasData = false;
        boolean hasBlockEntity = false;
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null && ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_ENTITY.getAsBoolean()) {
            stack = getBlockStack(state, level, pos, player);
            // アイテムを持たないブロックは通常のドロップに任せる(ItemStack.EMPTYは共有なので書き込んではいけない)
            if (stack.isEmpty()) return false;
            saveBlockEntity(stack, be, state, level, pos, player);
            var saved = be.saveWithoutMetadata();
            // setRemoved()だけでは、ゲームイベントの受信登録が残ってしまう(回収したスカルクカタリストが復活するなど)
            level.removeBlockEntity(pos);
            parts.states().keySet().forEach(part -> removeCopiedData(level, part, saved));
            hasData = true;
            hasBlockEntity = true;
            spawnParticles(level, brokenPos, ParticleTypes.SMALL_FLAME);
        } else {
            stack = new ItemStack(state.getBlock());
            // 粉雪は設置すると空のバケツが返ってくるので、バケツ入りでドロップすると無限に増やせてしまう
            if (stack.isEmpty() || stack.getItem() instanceof SolidBucketItem) return false;
        }

        var connected = Map.of(brokenPos, brokenState);
        if (player.isShiftKeyDown() && ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_STATE.getAsBoolean()) {
            saveBlockState(stack, state, List.of());
            if (parts.states().size() == 1) connected = BlockParts.findConnected(brokenState, level, brokenPos);
            hasData = true;
            spawnParticles(level, brokenPos, ParticleTypes.SOUL_FIRE_FLAME);
        }
        var drop = new CachedDrop(
                brokenPos,
                state.getBlock(),
                stack,
                player,
                connected,
                hasData,
                hasBlockEntity,
                new ArrayList<>(),
                new MutableBoolean());
        parts.states().keySet().forEach(part -> CACHE.put(new Key(level.dimension(), part), drop));
        return true;
    }

    /**
     * 大きな機械の端を埋める補助ブロックのように、自分では何も落とさず、別のブロックの一部になっているものを見分ける。
     *
     * @return 本体のブロック。補助ブロックでないならnull
     */
    @Nullable private static Block findMachine(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        var block = state.getBlock();
        var picked = pickBlock(state, level, pos, player);
        if (!(picked.getItem() instanceof BlockItem item) || isItemOf(picked, block)) return null;
        var machine = item.getBlock();
        var drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos), null, player.getMainHandItem());
        if (drops.stream().anyMatch(drop -> isItemOf(drop, block) || isItemOf(drop, machine))) return null;
        // 近くに本体がなければ、上に置かれた品物などを返しているだけ
        boolean isPart = BlockPos.findClosestMatch(pos, MACHINE_RANGE, MACHINE_RANGE, near -> level.getBlockState(near)
                        .is(machine))
                .isPresent();
        return isPart ? machine : null;
    }

    /**
     * 複数の部品でできたブロックには、保存した部品のデータの写しを、他の部品も持っているものがある。
     * 写しを残すと、それが壊れるときに登録まで消されてしまう(Waystonesのウェイストーンなど)ので、一緒に取り除く。
     * ただし、写しにない中身を持っている場合は、消滅させないように残しておく
     */
    private static void removeCopiedData(ServerLevel level, BlockPos pos, CompoundTag saved) {
        var be = level.getBlockEntity(pos);
        if (be == null) return;

        var data = be.saveWithoutMetadata();
        data.getAllKeys().removeIf(key -> data.get(key).equals(saved.get(key)));
        if (!data.isEmpty()) {
            var empty = be.getType().create(pos, be.getBlockState());
            if (empty == null) return;
            var emptyData = empty.saveWithoutMetadata();
            data.getAllKeys().removeIf(key -> data.get(key).equals(emptyData.get(key)));
        }
        if (data.isEmpty()) level.removeBlockEntity(pos);
    }

    /**
     * 通常のドロップとは別に、壊れるときに自分でアイテムを落とすブロックがある。
     * 二重に落とさないように、回収中のブロックがあった場所に出たそのブロックのアイテムを覚えておく。
     */
    public static void recordOwnDrop(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || isDroppingNormally || CACHE.isEmpty()) return;
        if (!(event.getEntity() instanceof ItemEntity drop)) return;
        CACHE.entrySet().stream()
                .filter(entry -> entry.getKey().level().equals(event.getLevel().dimension())
                        && isItemOf(drop.getItem(), entry.getValue().block())
                        && entry.getKey().pos().closerToCenterThan(drop.position(), OWN_DROP_RANGE))
                .min(Comparator.comparingDouble(entry -> entry.getKey().pos().distToCenterSqr(drop.position())))
                .ifPresent(entry -> entry.getValue().ownDrops().add(drop));
    }

    /** ブロックを表すアイテム。上に置かれた品物などを返すブロックもあるので、その場合はブロック自身のアイテムを使う */
    private static ItemStack getBlockStack(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        var picked = pickBlock(state, level, pos, player);
        var block = state.getBlock();
        if (picked.isEmpty() || isItemOf(picked, block) || block.asItem() == Items.AIR) return picked;

        // 組み立てた機械の部品のように、普段から元のブロックそのものとして扱われるものは、通常のドロップに任せる。
        // 二つのブロックを合わせたものは、落とすアイテムが元のブロックだけではないので含まれない
        var drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos), null, player.getMainHandItem());
        boolean isDisguised =
                picked.getItem() instanceof BlockItem && drops.stream().allMatch(drop -> drop.is(picked.getItem()));
        return isDisguised ? ItemStack.EMPTY : new ItemStack(block);
    }

    private static ItemStack pickBlock(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        var hitResult = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        return state.getCloneItemStack(hitResult, level, pos, player);
    }

    private static boolean isItemOf(ItemStack stack, Block block) {
        return stack.is(block.asItem()) || stack.getItem() instanceof BlockItem item && item.getBlock() == block;
    }

    private static void saveBlockState(ItemStack stack, BlockState state, List<Property<?>> ignored) {
        var properties = new CompoundTag();
        for (var property : state.getProperties()) {
            if (ignored.contains(property)) continue;
            properties.putString(property.getName(), getValueName(state, property));
        }
        stack.addTagElement(BlockItem.BLOCK_STATE_TAG, properties);
    }

    private static void spawnParticles(ServerLevel level, BlockPos pos, ParticleOptions particle) {
        level.sendParticles(particle, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0);
    }

    /**
     * ブロックエンティティの今の状態を、そのままアイテムに保存する。
     * <p>
     * 本体のデータはすべてBlockEntityTagに入る。アイテムのNBTは、同じ名前のものが複数の場所にある場合に次の順で優先する。
     * <p>
     * 1. ブロックエンティティ自身が書き出す値(BlockEntityTag)
     * <p>
     * 2. getCloneItemStackが設定した値
     * <p>
     * 3. 通常のドロップに付く値(名前や、modが設置時にアイテムから読み込む値)
     **/
    private static void saveBlockEntity(
            ItemStack stack, BlockEntity be, BlockState state, ServerLevel level, BlockPos pos, Player player) {
        Block.getDrops(state, level, pos, be, player, player.getMainHandItem()).stream()
                .filter(drop -> drop.is(stack.getItem()) && drop.hasTag())
                .findFirst()
                .ifPresent(drop -> {
                    var tag = stack.getOrCreateTag();
                    for (String key : drop.getTag().getAllKeys()) {
                        if (!tag.contains(key))
                            tag.put(key, drop.getTag().get(key).copy());
                    }
                });
        var data = be.saveWithoutMetadata();
        // 空のチェストなどが普通のアイテムと重ならなくなるのを防ぐ
        if (data.getTagType(ITEMS_KEY) == Tag.TAG_LIST
                && data.getList(ITEMS_KEY, Tag.TAG_COMPOUND).isEmpty()) data.remove(ITEMS_KEY);
        if (data.contains(FORGE_CAPS_KEY, Tag.TAG_COMPOUND)
                && data.getCompound(FORGE_CAPS_KEY).isEmpty()) data.remove(FORGE_CAPS_KEY);
        // 他modが追加したデータが初期値のまま残っているだけなら、それも保存しない
        if (data.size() == 1 && data.contains(FORGE_CAPS_KEY) && isInitialCaps(data, be)) data.remove(FORGE_CAPS_KEY);
        BlockItem.setBlockEntityData(stack, be.getType(), data);
    }

    private static boolean isInitialCaps(CompoundTag data, BlockEntity be) {
        var initial = be.getType().create(be.getBlockPos(), be.getBlockState());
        return initial != null
                && data.get(FORGE_CAPS_KEY).equals(initial.saveWithoutMetadata().get(FORGE_CAPS_KEY));
    }

    /**
     * ブロックのドロップの代わりに、保存しておいたアイテムを落とす。
     *
     * @return 通常のドロップを取りやめるならtrue
     */
    public static boolean replaceDrop(
            BlockState state,
            Level level,
            BlockPos pos,
            @Nullable BlockEntity be,
            @Nullable Entity entity,
            ItemStack tool) {
        if (BROKEN.isEmpty() || !(level instanceof ServerLevel serverLevel)) return false;
        isDroppingNormally = true;
        boolean isReplaced = replaceDrop(state, serverLevel, pos.immutable(), be, entity, tool);
        if (isReplaced) finishDrop();
        return isReplaced;
    }

    public static void finishDrop() {
        isDroppingNormally = false;
    }

    private static boolean replaceDrop(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            @Nullable BlockEntity be,
            @Nullable Entity entity,
            ItemStack tool) {
        var key = new Key(level.dimension(), pos);
        DROPPED.add(key);
        if (level.getBlockState(pos) == state) {
            if (!CACHE.containsKey(key)) saveLinkedDrop(state, level, pos, be, entity, tool);
            skipEmptyParts(level, pos, state.getBlock());
        }
        var cached = CACHE.remove(key);
        if (cached == null) return false;

        // ブロックが自分で落とした分は空の状態のものなので、中身を保存したアイテムに置き換える
        if (cached.hasBlockEntity()) cached.ownDrops().forEach(ItemEntity::discard);

        var item = cached.stack().getItem();
        boolean isBrokenPart = pos.equals(cached.pos());
        // データを保存したアイテムに置き換えるだけなら、通常のドロップを調べる必要はない
        var drops = isBrokenPart && cached.hasData() && cached.dropped().isFalse()
                ? List.<ItemStack>of()
                : Block.getDrops(state, level, pos, be, entity, tool);
        boolean dropsItself = drops.stream().anyMatch(drop -> drop.is(item));
        // 複数の部品でできたものは、全体で1個だけ落とす
        if (cached.dropped().isTrue()) {
            if (!dropsItself) return false;
            drops.stream().filter(drop -> !drop.is(item)).forEach(drop -> Block.popResource(level, pos, drop));
            state.spawnAfterBreak(level, pos, tool, false);
            return true;
        }
        // 壊された部品ではなく、連動して壊れた部品がアイテムを落とすブロックもある
        if (!dropsItself && !isBrokenPart) return false;
        cached.dropped().setTrue();
        if (!cached.hasBlockEntity() && !cached.ownDrops().isEmpty()) return false;

        // 保存するデータがなく、通常のドロップにブロック自身が含まれているならそのまま使う
        // (二重ハーフブロックや複数本のろうそくが1個に減るのを防ぐ)
        if (!cached.hasData() && dropsItself) return false;

        useMainState(cached, level);
        level.addFreshEntity(
                new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, cached.stack()));
        state.spawnAfterBreak(level, pos, tool, false);
        return true;
    }

    /**
     * ブロックの中には、隣が消えても反応せず、壊れるときに自分で残りの部品を消すものもある。
     * つながっていた同じブロックが何も落とさずに消えていたら部品だったと分かるので、アイテムから置かれる部品の状態を保存し直す
     */
    private static void useMainState(CachedDrop cached, ServerLevel level) {
        if (cached.connected().size() == 1) return;
        var parts = new HashMap<>(cached.connected());
        // まだ残っているものや、別に壊されたものは、部品ではなく別々に置かれたもの
        parts.keySet().removeIf(part -> {
            if (part.equals(cached.pos())) return false;
            return level.getBlockState(part).is(cached.block())
                    || DROPPED.contains(new Key(level.dimension(), part))
                    || BROKEN.stream()
                            .anyMatch(broken -> broken.level().equals(level.dimension())
                                    && broken.pos().equals(part));
        });
        if (parts.size() == 1) return;
        // 部品の区別(左右など)は、設置するときにブロック自身が決める
        var roles = BlockParts.findRoles(parts.values());
        var main = BlockParts.findMain(parts, roles, level, cached.pos(), cached.player());
        saveBlockState(cached.stack(), parts.get(main), roles);
    }

    /**
     * 壊されたブロックに連動して機械の本体などが壊れるときは、それもアイテムに保存する。
     * 既に取り除かれた後だと中身が散らばっているかもしれないので、まだワールドにあるものだけを対象にする
     */
    private static void saveLinkedDrop(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            @Nullable BlockEntity be,
            @Nullable Entity entity,
            ItemStack tool) {
        for (var broken : BROKEN) {
            if (!broken.level().equals(level.dimension())
                    || !state.is(broken.block())
                    || broken.pos().equals(pos)
                    || !broken.pos().closerThan(pos, MACHINE_RANGE * 2)) continue;
            if (Block.getDrops(state, level, pos, be, entity, tool).stream()
                    .noneMatch(drop -> isItemOf(drop, state.getBlock()))) return;
            saveDrop(state, level, pos, broken.player());
            return;
        }
    }

    /**
     * 連動して壊れた隣同士のうち片方だけがデータを持つなら、合わせて一つのものなので、データを持つ本体の分だけを落とす。
     * 範囲採掘などで、部品のそれぞれに壊すイベントが来ることもある
     */
    private static void skipEmptyParts(ServerLevel level, BlockPos pos, Block block) {
        var linked = CACHE.get(new Key(level.dimension(), pos));
        if (linked == null) return;
        for (var direction : Direction.values()) {
            var neighbor = CACHE.get(new Key(level.dimension(), pos.relative(direction)));
            if (neighbor == null || neighbor.block() != block) continue;
            if (linked.hasBlockEntity() == neighbor.hasBlockEntity()) continue;
            (linked.hasBlockEntity() ? neighbor : linked).dropped().setTrue();
        }
    }

    /**
     * まとめて採掘する道具など、ブロックを壊すイベントを出さずにドロップだけを計算するmodのための処理。
     * ブロックエンティティの中身は既に散らばっているかもしれないので、それを持たないブロックだけを対象にする。
     */
    public static List<ItemStack> modifyDrops(
            List<ItemStack> drops, BlockState state, @Nullable Entity entity, ItemStack tool) {
        if (!(entity instanceof Player) || state.hasBlockEntity() || !isMainPart(state)) return drops;
        if (state.is(AETags.Blocks.FEATHER_TOUCH_IGNORED)) return drops;
        if (AEUtil.getEnchantmentLevel(AEEnchantments.FEATHER_TOUCH, tool) <= 0) return drops;
        var stack = new ItemStack(state.getBlock());
        if (stack.isEmpty() || stack.getItem() instanceof SolidBucketItem) return drops;
        return drops.stream().anyMatch(drop -> drop.is(stack.getItem())) ? drops : List.of(stack);
    }

    // 何らかの理由でドロップの処理まで進まなかった場合の保険(メモリリーク防止)
    public static void clearCache() {
        CACHE.clear();
        BROKEN.clear();
        DROPPED.clear();
        isDroppingNormally = false;
    }

    private static <T extends Comparable<T>> String getValueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    // 場所が分からないとBlockPartsを使えないので、バニラと同じ形の複数ブロックのもの(ドアやベッド)だけ、片方を対象から外す
    private static boolean isMainPart(BlockState state) {
        return !checkBlockState(state, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER)
                && !checkBlockState(state, BlockStateProperties.BED_PART, BedPart.FOOT);
    }

    static <T extends Comparable<T>> boolean checkBlockState(BlockState state, Property<T> property, T value) {
        return state.hasProperty(property) && state.getValue(property) == value;
    }

    record Key(ResourceKey<Level> level, BlockPos pos) {}

    /** @param block 一緒に壊れたら保存するブロック。補助ブロックが壊された場合は、その本体 */
    record Broken(ResourceKey<Level> level, BlockPos pos, Block block, Player player) {}

    /**
     * @param pos 実際に壊された位置
     * @param connected 壊される前につながっていた同じブロック。状態を保存するときだけ調べる
     * @param hasData ブロックエンティティかブロック状態を保存しているか
     * @param hasBlockEntity ブロックエンティティを保存しているか
     * @param ownDrops ブロックが自分で落としたアイテム
     * @param dropped もうアイテムを落としたかどうか
     */
    record CachedDrop(
            BlockPos pos,
            Block block,
            ItemStack stack,
            Player player,
            Map<BlockPos, BlockState> connected,
            boolean hasData,
            boolean hasBlockEntity,
            List<ItemEntity> ownDrops,
            MutableBoolean dropped) {}
}
