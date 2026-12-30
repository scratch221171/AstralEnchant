package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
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
import net.scratch221171.astralenchant.Constants;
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
    /** 複数の部品でできている場合は、すべての部品の位置に同じものを入れる */
    private static final Map<Key, CachedDrop> CACHE = new HashMap<>();

    private static final List<Broken> BROKEN = new ArrayList<>();
    /** ブロックエンティティからデータを取り出したもの */
    private static final List<CachedDrop> TAKEN = new ArrayList<>();

    private static final Set<Key> DROPPED = new HashSet<>();
    /** 部品と本体の両方が落ちて増えないように、自分自身を落としたブロックと、普段は何も落とさないのにアイテムにした部品を覚えておく */
    private static final List<SelfDrop> SELF_DROPS = new ArrayList<>();

    private static final List<PartDrop> PART_DROPS = new ArrayList<>();
    /** ブロックが自分で落としたアイテムと区別するために覚えておく */
    private static boolean isDroppingNormally;
    /** 壊すイベントが来ていて、ここでドロップを決めているブロック */
    @Nullable private static Key dropping;

    public static void createStack(BlockEvent.BreakEvent event) {
        var player = event.getPlayer();
        if (!(player.level() instanceof ServerLevel level)) return;
        if (AEUtil.getEnchantmentLevel(AEEnchantments.FEATHER_TOUCH, player.getMainHandItem()) <= 0) return;

        var pos = event.getPos().immutable();
        var state = event.getState();
        if (state.is(AETags.Blocks.FEATHER_TOUCH_IGNORED)) return;
        // ドロップの処理まで進まないので、ここで止めないと、下のsetRemoved()によって中身ごと消滅する
        if (player.getAbilities().instabuild || !state.canHarvestBlock(level, pos, player)) return;

        // 同じものに二度イベントが来ても、取り出した後の空のデータで上書きしない
        var saved = CACHE.get(new Key(level.dimension(), pos));
        if (saved != null && saved.hasBlockEntity() && saved.dropped().isFalse() && state.is(saved.block())) {
            // まだ壊れていないので、ここまでに出たアイテムは周りの別のブロックのもの
            saved.ownDrops().clear();
            return;
        }

        var machine = findMachine(state, level, pos, player);
        BROKEN.add(new Broken(
                level.dimension(),
                pos,
                machine == null ? state.getBlock() : machine,
                player,
                machine == state.getBlock()));
        // 補助ブロックは、本体が一緒に壊れてドロップするときに保存する
        // 1.20.1の経験値はドロップとは別に、このイベントの値で決まる
        if (machine == null && saveDrop(state, level, pos, player)) event.setExpToDrop(0);
    }

    /** データを保存できないブロックでサーバーを落とさないように、その場合は通常のドロップに任せる */
    private static boolean saveDrop(BlockState brokenState, ServerLevel level, BlockPos brokenPos, Player player) {
        var taken = new ArrayList<TakenData>();
        try {
            return saveDrop(brokenState, level, brokenPos, player, taken);
        } catch (RuntimeException e) {
            Constants.LOGGER.error("Could not save the data of {} at {}", brokenState, brokenPos, e);
            taken.forEach(data -> putBack(data, ItemStack.EMPTY));
            return false;
        }
    }

    /** 複数の部品でできたものは、どこを壊しても、アイテムから置かれる部品を保存する */
    private static boolean saveDrop(
            BlockState brokenState, ServerLevel level, BlockPos brokenPos, Player player, List<TakenData> taken) {
        var parts = BlockParts.find(brokenState, level, brokenPos, player);
        var pos = parts.main();
        var state = parts.states().get(pos);

        ItemStack stack;
        boolean hasBlockEntity = false;
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null && ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_ENTITY.getAsBoolean()) {
            stack = getBlockStack(state, level, pos, player);
            var empty = saveEmpty(be, state, level);
            // ItemStack.EMPTYは共有なので書き込んではいけない
            if (stack.isEmpty() || empty == null || placesOtherData(stack, be)) return false;
            saveBlockEntity(stack, be, state, level, pos, player);
            var saved = be.saveWithoutMetadata();
            // 中身をワールド側で管理しているブロックは、先に取り除くと中身ごと消えてしまう(Refined Storageなど)
            if (!saved.equals(empty)) {
                // setRemoved()だけでは、ゲームイベントの受信登録が残ってしまう(回収したスカルクカタリストが復活するなど)
                takeBlockEntity(level, pos);
                taken.add(new TakenData(be, saved));
                // getBlockEntity()は空のものを作り直してしまうので、取り除いたばかりの位置は調べない
                for (var part : parts.states().keySet()) {
                    if (!part.equals(pos)) removeCopiedData(level, part, saved, taken);
                }
            }
            hasBlockEntity = true;
            spawnParticles(level, brokenPos, ParticleTypes.SMALL_FLAME);
        } else {
            stack = new ItemStack(state.getBlock());
            // 粉雪は設置すると空のバケツが返ってくるので、バケツ入りでドロップすると無限に増やせてしまう
            if (stack.isEmpty() || stack.getItem() instanceof SolidBucketItem) return false;
        }

        boolean hasState = player.isShiftKeyDown()
                && ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_STATE.getAsBoolean();
        if (hasState) {
            saveBlockState(stack, state, List.of());
            spawnParticles(level, brokenPos, ParticleTypes.SOUL_FIRE_FLAME);
        }
        var connected = parts.states().size() == 1
                ? BlockParts.findConnected(brokenState, level, brokenPos)
                : Map.of(brokenPos, brokenState);
        var drop = new CachedDrop(
                brokenPos,
                state.getBlock(),
                stack,
                player,
                connected,
                hasState,
                hasBlockEntity,
                taken,
                new ArrayList<>(),
                new MutableBoolean());
        parts.states().keySet().forEach(part -> CACHE.put(new Key(level.dimension(), part), drop));
        if (hasBlockEntity) TAKEN.add(drop);
        return true;
    }

    /** 自分では何も落とさず、大きなものの一部になっているブロックの本体を探す */
    @Nullable private static Block findMachine(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        var machine = findOtherMachine(state, level, pos, player);
        if (machine != null) return machine;
        return isDroplessPart(state, level, pos, player) ? state.getBlock() : null;
    }

    /** 壊すと、つながっている同じブロックのうち本体だけがアイテムを落とすもの */
    private static boolean isDroplessPart(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        if (level.getBlockEntity(pos) == null
                || !getDrops(state, level, pos, player).isEmpty()) return false;
        // 連動して壊れると分かっている部品は、本体のデータをそのまま保存できる
        if (BlockParts.find(state, level, pos, player).states().size() > 1) return false;
        return BlockParts.findConnected(state, level, pos, true).entrySet().stream()
                .anyMatch(part -> part.getValue() != state
                        && !getDrops(part.getValue(), level, part.getKey(), player)
                                .isEmpty());
    }

    private static List<ItemStack> getDrops(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        return getDrops(state, level, pos, level.getBlockEntity(pos), player.getMainHandItem());
    }

    /**
     * 調べているだけなのに、プレイヤーを渡すと、出たアイテムを持ち物に入れてしまうmodがある(GregTechの磁力の道具など)。
     * ブロックエンティティの中身を抜き取ってしまうブロックもある
     */
    private static List<ItemStack> getDrops(
            BlockState state, ServerLevel level, BlockPos pos, @Nullable BlockEntity be, ItemStack tool) {
        var data = trySave(be);
        var drops = BlockParts.probe(() -> Block.getDrops(state, level, pos, be, null, tool));
        if (data != null && hasLostData(data, trySave(be))) be.load(data);
        return drops;
    }

    /** 初期値が書き足されるなど、減っていない変化は戻さない */
    private static boolean hasLostData(Tag before, @Nullable Tag after) {
        if (before instanceof CompoundTag old && after instanceof CompoundTag now)
            return old.getAllKeys().stream().anyMatch(key -> hasLostData(old.get(key), now.get(key)));
        if (before instanceof CollectionTag<?> old && after instanceof CollectionTag<?> now)
            return old.size() > now.size()
                    || IntStream.range(0, old.size()).anyMatch(i -> hasLostData(old.get(i), now.get(i)));
        if (before instanceof NumericTag old && after instanceof NumericTag now)
            return old.getAsDouble() > now.getAsDouble();
        return after == null;
    }

    @Nullable private static CompoundTag trySave(@Nullable BlockEntity be) {
        if (be == null) return null;
        try {
            return be.saveWithoutMetadata();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** 大きな機械の端を埋める補助ブロックのように、本体とは別のブロックになっているもの */
    @Nullable private static Block findOtherMachine(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        var block = state.getBlock();
        var picked = pickBlock(state, level, pos, player);
        if (!(picked.getItem() instanceof BlockItem item) || isItemOf(picked, block)) return null;
        var machine = item.getBlock();
        var drops = getDrops(state, level, pos, player);
        if (drops.stream().anyMatch(drop -> isItemOf(drop, block) || isItemOf(drop, machine))) return null;
        // 近くに本体がなければ、上に置かれた品物などを返しているだけ
        boolean isPart = BlockPos.findClosestMatch(pos, MACHINE_RANGE, MACHINE_RANGE, near -> level.getBlockState(near)
                        .is(machine))
                .isPresent();
        return isPart ? machine : null;
    }

    /**
     * 部品のデータの写しを他の部品も持っていると、それが壊れるときに登録まで消されてしまう(Waystonesのウェイストーンなど)。
     * ただし、写しにない中身を持っている場合は、消滅させないように残しておく
     */
    private static void removeCopiedData(ServerLevel level, BlockPos pos, CompoundTag saved, List<TakenData> taken) {
        var be = level.getBlockEntity(pos);
        if (be == null) return;

        var original = be.saveWithoutMetadata();
        var data = original.copy();
        data.getAllKeys().removeIf(key -> data.get(key).equals(saved.get(key)));
        if (!data.isEmpty()) {
            try {
                var empty = be.getType().create(pos, be.getBlockState());
                if (empty == null) return;
                var emptyData = empty.saveWithoutMetadata();
                data.getAllKeys().removeIf(key -> data.get(key).equals(emptyData.get(key)));
            } catch (RuntimeException e) {
                // ワールドに置かれていないと動かないブロックは比べられない
                Constants.LOGGER.debug("Could not create an empty {}", be.getBlockState(), e);
                return;
            }
        }
        if (!data.isEmpty()) return;
        takeBlockEntity(level, pos);
        taken.add(new TakenData(be, original));
    }

    /** レベルから取り除くと隣に通知されて、まだ壊していないのに、つながった部品が先に消えてしまうことがある */
    private static void takeBlockEntity(ServerLevel level, BlockPos pos) {
        level.getChunkAt(pos).removeBlockEntity(pos);
    }

    /**
     * 通常のドロップとは別に、壊れるときに自分でアイテムを落とすブロックがあるので、二重に落とさないように覚えておく。
     * 中身は既に取り出した後で、落ちたものは空なので、中身を保存したアイテムに置き換える
     */
    public static void recordOwnDrop(EntityJoinLevelEvent event) {
        if (BlockParts.cancelProbedDrop(event)) return;
        if (event.getLevel().isClientSide || isDroppingNormally || CACHE.isEmpty() && PART_DROPS.isEmpty()) return;
        if (!(event.getEntity() instanceof ItemEntity drop)) return;
        if (isAlreadyDropped(drop, event.getLevel())) {
            event.setCanceled(true);
            return;
        }
        CACHE.entrySet().stream()
                .filter(entry -> entry.getKey().level().equals(event.getLevel().dimension())
                        && isItemOf(drop.getItem(), entry.getValue().block())
                        && entry.getKey().pos().closerToCenterThan(drop.position(), OWN_DROP_RANGE))
                .min(Comparator.comparingDouble(entry -> entry.getKey().pos().distToCenterSqr(drop.position())))
                .ifPresent(entry -> {
                    entry.getValue().ownDrops().add(drop);
                    var cached = findWithData(entry.getKey(), entry.getValue());
                    if (cached != entry.getValue()) cached.ownDrops().add(drop);
                    if (!cached.hasBlockEntity() || cached.dropped().isTrue()) return;
                    useMainPart(cached, (ServerLevel) event.getLevel());
                    drop.setItem(cached.stack());
                    cached.dropped().setTrue();
                });
    }

    /** データを持たない部品の位置に落とすブロックでは、隣にある本体のデータを使う */
    private static CachedDrop findWithData(Key key, CachedDrop cached) {
        if (cached.hasBlockEntity()) return cached;
        return Arrays.stream(Direction.values())
                .map(direction -> CACHE.get(new Key(key.level(), key.pos().relative(direction))))
                .filter(neighbor -> neighbor != null
                        && neighbor.block() == cached.block()
                        && neighbor.hasBlockEntity()
                        && neighbor.dropped().isFalse())
                .findFirst()
                .orElse(cached);
    }

    /**
     * 普段は何も落とさないのでアイテムにしたブロックが、その後で自分でもアイテムを落とした。
     * 先に落とした方がワールドにないなら、他のmodが集めて、まとめて落とし直したもの(FTB Ultimineなど)
     */
    private static boolean isAlreadyDropped(ItemEntity drop, Level level) {
        return PART_DROPS.stream()
                .anyMatch(part -> part.drop().isAddedToWorld()
                        && part.key().level().equals(level.dimension())
                        && part.key().pos().equals(drop.blockPosition())
                        && isItemOf(drop.getItem(), part.cached().block()));
    }

    /** 上に置かれた品物などを返すブロックもあるので、その場合はブロック自身のアイテムを使う */
    private static ItemStack getBlockStack(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        var picked = pickBlock(state, level, pos, player);
        var block = state.getBlock();
        if (picked.isEmpty() || isItemOf(picked, block) || block.asItem() == Items.AIR) return picked;

        // 組み立てた機械の部品のように、普段から元のブロックとして扱われるものは、通常のドロップに任せる
        var drops = getDrops(state, level, pos, player);
        boolean isDisguised =
                picked.getItem() instanceof BlockItem && drops.stream().allMatch(drop -> drop.is(picked.getItem()));
        return isDisguised ? ItemStack.EMPTY : new ItemStack(block);
    }

    private static ItemStack pickBlock(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        var hitResult = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        try {
            return state.getCloneItemStack(hitResult, level, pos, player);
        } catch (RuntimeException e) {
            // 中クリックが壊れているブロックでサーバーを落とさないように、通常のドロップに任せる
            Constants.LOGGER.debug("Could not pick {}", state, e);
            return ItemStack.EMPTY;
        }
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

    /** 置くと別のブロックになるので、データを戻せない(Create: Enchantment Industryのブレイズエンチャンターなど) */
    private static boolean placesOtherData(ItemStack stack, BlockEntity be) {
        return stack.getItem() instanceof BlockItem item
                && item.getBlock() != be.getBlockState().getBlock()
                && !be.getType().isValid(item.getBlock().defaultBlockState());
    }

    /**
     * 設置するときは、まず空の状態が保存される。それができないブロックは、データの付いたアイテムを置くとサーバーが落ちてしまう
     *
     * @return 保存できないブロックならnull
     */
    @Nullable private static CompoundTag saveEmpty(BlockEntity be, BlockState state, ServerLevel level) {
        var empty = be.getType().create(be.getBlockPos(), state);
        if (empty == null) return new CompoundTag();
        try {
            return empty.saveWithoutMetadata();
        } catch (RuntimeException e) {
            // ワールドに置かれていないと保存できないだけかもしれない
            empty.setLevel(level);
        }
        try {
            return empty.saveWithoutMetadata();
        } catch (RuntimeException e) {
            Constants.LOGGER.debug("Could not save an empty {}", state, e);
            return null;
        }
    }

    /**
     * 同じ名前のNBTが複数の場所にある場合は、次の順で優先する。
     * <p>
     * 1. ブロックエンティティ自身が書き出す値(BlockEntityTag)
     * <p>
     * 2. getCloneItemStackが設定した値
     * <p>
     * 3. 通常のドロップに付く値(名前や、modが設置時にアイテムから読み込む値)
     */
    private static void saveBlockEntity(
            ItemStack stack, BlockEntity be, BlockState state, ServerLevel level, BlockPos pos, Player player) {
        getDrops(state, level, pos, be, player.getMainHandItem()).stream()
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
        // 他modのデータが初期値のまま残っているだけなら、それも保存しない
        if (data.size() == 1 && data.contains(FORGE_CAPS_KEY) && isInitialCaps(data, be)) data.remove(FORGE_CAPS_KEY);
        BlockItem.setBlockEntityData(stack, be.getType(), data);
    }

    private static boolean isInitialCaps(CompoundTag data, BlockEntity be) {
        var initial = be.getType().create(be.getBlockPos(), be.getBlockState());
        return initial != null
                && data.get(FORGE_CAPS_KEY).equals(initial.saveWithoutMetadata().get(FORGE_CAPS_KEY));
    }

    /** @return 通常のドロップを取りやめるならtrue */
    public static boolean replaceDrop(
            BlockState state, Level level, BlockPos pos, @Nullable BlockEntity be, ItemStack tool) {
        if (BROKEN.isEmpty() || !(level instanceof ServerLevel serverLevel)) return false;
        isDroppingNormally = true;
        var key = new Key(serverLevel.dimension(), pos.immutable());
        dropping = CACHE.containsKey(key) ? key : null;
        boolean isReplaced = replaceDrop(state, serverLevel, pos.immutable(), be, tool);
        if (isReplaced) finishDrop();
        return isReplaced;
    }

    public static void finishDrop() {
        isDroppingNormally = false;
        dropping = null;
    }

    private static boolean replaceDrop(
            BlockState state, ServerLevel level, BlockPos pos, @Nullable BlockEntity be, ItemStack tool) {
        var key = new Key(level.dimension(), pos);
        var saved = CACHE.get(key);
        if (saved != null
                && !state.is(saved.block())
                && getDrops(state, level, pos, be, tool).stream()
                        .noneMatch(drop -> drop.is(saved.stack().getItem()))) {
            // 壊れた後に、置き換わった先のブロック(空気など)のドロップまで出すmodがある
            return false;
        }
        DROPPED.add(key);
        if (level.getBlockState(pos) == state) {
            if (!CACHE.containsKey(key)) saveLinkedDrop(state, level, pos, be, tool);
            skipEmptyParts(level, pos, state.getBlock());
        }
        var cached = CACHE.remove(key);
        if (cached == null) return false;

        var block = state.getBlock();
        var item = cached.stack().getItem();
        boolean isLinked = tool.isEmpty();
        boolean isBrokenPart = pos.equals(cached.pos());
        boolean isSavedInOwnDrop = cached.hasBlockEntity() && !cached.ownDrops().isEmpty();
        // データを保存したアイテムに置き換えるだけなら、通常のドロップを調べる必要はない
        boolean isReplacedAlone = isBrokenPart
                && !isLinked
                && cached.hasData()
                && cached.connected().size() == 1
                && (cached.dropped().isFalse() || isSavedInOwnDrop);
        var drops = isReplacedAlone ? List.<ItemStack>of() : getDrops(state, level, pos, be, tool);
        boolean dropsItself = drops.stream().anyMatch(drop -> drop.is(item));
        if (dropsItself) {
            SELF_DROPS.add(new SelfDrop(key, block, isLinked));
            boolean isCollected = discardPartDrops(key, block, isLinked);
            if (isCollected && !cached.hasBlockEntity()) cached.dropped().setTrue();
        }
        if (isSavedInOwnDrop) {
            // 中身が入っているのは最初の1個だけ
            cached.ownDrops().stream().skip(1).forEach(ItemEntity::discard);
            if (!dropsItself && !isBrokenPart) return false;
            state.spawnAfterBreak(level, pos, tool, false);
            return true;
        }
        if (cached.dropped().isTrue()) {
            if (!dropsItself) return false;
            drops.stream().filter(drop -> !drop.is(item)).forEach(drop -> Block.popResource(level, pos, drop));
            state.spawnAfterBreak(level, pos, tool, false);
            return true;
        }
        // 壊された部品ではなく、連動して壊れた部品がアイテムを落とすブロックもある
        if (!dropsItself && !isBrokenPart) return false;
        boolean isForcedPart = !dropsItself && !cached.hasBlockEntity();
        if (isForcedPart && SELF_DROPS.stream().anyMatch(self -> self.isWholeOf(cached, key, isLinked))) return false;
        cached.dropped().setTrue();
        if (!cached.hasBlockEntity() && !cached.ownDrops().isEmpty()) return false;

        // 二重ハーフブロックや複数本のろうそくが1個に減るのを防ぐ
        if (!cached.hasData() && dropsItself) return false;

        useMainPart(cached, level);
        var drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, cached.stack());
        level.addFreshEntity(drop);
        if (isForcedPart) PART_DROPS.add(new PartDrop(cached, key, drop, isLinked));
        state.spawnAfterBreak(level, pos, tool, false);
        return true;
    }

    /**
     * 壊れるときに自分で残りの部品を壊すブロックは、本体だけがアイテムを落とす。先に落ちた部品のアイテムは取り消す
     *
     * @return 既に回収されていて、取り消せないものがあればtrue
     */
    private static boolean discardPartDrops(Key key, Block block, boolean isLinked) {
        var whole = new SelfDrop(key, block, isLinked);
        var parts = PART_DROPS.stream()
                .filter(part -> whole.isWholeOf(part.cached(), part.key(), part.isLinked()))
                .toList();
        PART_DROPS.removeAll(parts);
        boolean isCollected = parts.stream()
                .anyMatch(part -> part.drop().isRemoved() || !part.drop().isAddedToWorld());
        parts.forEach(part -> part.drop().discard());
        return isCollected;
    }

    /**
     * 隣が消えても反応せず、壊れるときに自分で残りの部品を消すブロックもある。
     * つながっていた同じブロックが何も落とさずに消えていたら、部品だったと分かる
     */
    private static void useMainPart(CachedDrop cached, ServerLevel level) {
        if (!cached.hasData() || cached.connected().size() == 1) return;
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
        if (cached.hasState()) saveBlockState(cached.stack(), parts.get(main), roles);
        // 中身を落として消えた本体の位置などしか入っていないので、残しておくと、本体のない部品として設置されてしまう
        if (!main.equals(cached.pos()) && !hasItems(cached)) cached.stack().removeTagKey(BlockItem.BLOCK_ENTITY_TAG);
    }

    private static boolean hasItems(CachedDrop cached) {
        return cached.taken().stream()
                .anyMatch(taken -> taken.be() instanceof Container container && !container.isEmpty());
    }

    /** 既に取り除かれた後だと中身が散らばっているかもしれないので、まだワールドにあるものだけを対象にする */
    private static void saveLinkedDrop(
            BlockState state, ServerLevel level, BlockPos pos, @Nullable BlockEntity be, ItemStack tool) {
        for (var broken : BROKEN) {
            if (!broken.level().equals(level.dimension())
                    || !state.is(broken.block())
                    || broken.pos().equals(pos)
                    || !broken.pos().closerThan(pos, MACHINE_RANGE * 2)) continue;
            var drops = getDrops(state, level, pos, be, tool);
            boolean dropsItself = drops.stream().anyMatch(drop -> isItemOf(drop, state.getBlock()));
            if (dropsItself || broken.isDroplessPart() && !drops.isEmpty())
                saveDrop(state, level, pos, broken.player());
            return;
        }
    }

    /** 連動して壊れた隣同士のうち片方だけがデータを持つなら、合わせて一つのものとみなす */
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
     * ブロックを壊すイベントを出さずに、ドロップだけを計算するmodのための処理。
     * 中身は既に散らばっているかもしれないので、ブロックエンティティを持たないブロックだけを対象にする
     */
    public static List<ItemStack> modifyDrops(
            List<ItemStack> drops,
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            @Nullable Entity entity,
            ItemStack tool) {
        if (!(entity instanceof Player) || state.hasBlockEntity() || !isMainPart(state)) return drops;
        if (dropping != null && dropping.equals(new Key(level.dimension(), pos))) return drops;
        if (state.is(AETags.Blocks.FEATHER_TOUCH_IGNORED)) return drops;
        if (AEUtil.getEnchantmentLevel(AEEnchantments.FEATHER_TOUCH, tool) <= 0) return drops;
        var stack = new ItemStack(state.getBlock());
        if (stack.isEmpty() || stack.getItem() instanceof SolidBucketItem) return drops;
        return drops.stream().anyMatch(drop -> drop.is(stack.getItem())) ? drops : List.of(stack);
    }

    // ドロップの処理まで進まなかったものが残り続けるのを防ぐ
    public static void clearCache() {
        var unused = TAKEN.stream().filter(cached -> cached.dropped().isFalse()).toList();
        TAKEN.clear();
        CACHE.clear();
        BROKEN.clear();
        DROPPED.clear();
        SELF_DROPS.clear();
        PART_DROPS.clear();
        finishDrop();
        unused.forEach(cached -> cached.taken().forEach(taken -> putBack(taken, cached.stack())));
    }

    /**
     * データを取り出したのにアイテムが落ちなかったときに、エンチャントがない場合と同じ結果に戻す。
     * イベントの後で壊すのをやめるmodや、先に全部のイベントを出した後で、一つずつ壊すとまとめて消えるブロックなどがある
     */
    private static void putBack(TakenData taken, ItemStack stack) {
        var old = taken.be();
        var pos = old.getBlockPos();
        if (!(old.getLevel() instanceof ServerLevel level) || !level.isLoaded(pos)) return;
        var state = level.getBlockState(pos);
        if (!state.is(old.getBlockState().getBlock())) {
            if (old instanceof Container container && !dropsWithContents(old, stack, level))
                Containers.dropContents(level, pos, container);
            return;
        }
        try {
            var be = old.getType().create(pos, state);
            if (be == null) return;
            be.load(taken.data());
            level.setBlockEntity(be);
        } catch (RuntimeException e) {
            Constants.LOGGER.error("Could not restore the data of {} at {}", state, pos, e);
        }
    }

    /** シュルカーボックスのように、普段から中身ごとアイテムになるもの */
    private static boolean dropsWithContents(BlockEntity be, ItemStack stack, ServerLevel level) {
        return getDrops(be.getBlockState(), level, be.getBlockPos(), be, ItemStack.EMPTY).stream()
                .anyMatch(drop -> drop.is(stack.getItem()) && BlockItem.getBlockEntityData(drop) != null);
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

    /**
     * @param block 補助ブロックが壊された場合は、その本体
     * @param isDroplessPart 本体と同じブロックの部品で、自分では何も落とさない
     */
    record Broken(ResourceKey<Level> level, BlockPos pos, Block block, Player player, boolean isDroplessPart) {}

    /** 取り出したデータ。壊れなかったときに元に戻す */
    record TakenData(BlockEntity be, CompoundTag data) {}

    /** @param isLinked 道具ではなく、他の部品に連動して壊れた */
    record SelfDrop(Key key, Block block, boolean isLinked) {
        boolean isWholeOf(CachedDrop part, Key partKey, boolean isPartLinked) {
            return part.block() == block
                    && !partKey.equals(key)
                    && partKey.level().equals(key.level())
                    && part.connected().containsKey(key.pos())
                    && (isLinked || isPartLinked || isMainOf(part));
        }

        /** 両方とも道具で壊されていても、もう一方だけがアイテムからは置かれない状態なら、こちらの部品だと分かる */
        private boolean isMainOf(CachedDrop part) {
            var states = new HashMap<BlockPos, BlockState>();
            states.put(key.pos(), part.connected().get(key.pos()));
            states.put(part.pos(), part.connected().get(part.pos()));
            var roles = BlockParts.findRoles(states.values());
            var level = (ServerLevel) part.player().level();
            return !roles.isEmpty()
                    && BlockParts.findMain(states, roles, level, part.pos(), part.player())
                            .equals(key.pos());
        }
    }

    record PartDrop(CachedDrop cached, Key key, ItemEntity drop, boolean isLinked) {}

    /**
     * @param connected 壊される前につながっていた同じブロック
     * @param hasState スニークによってブロックの状態を保存した
     */
    record CachedDrop(
            BlockPos pos,
            Block block,
            ItemStack stack,
            Player player,
            Map<BlockPos, BlockState> connected,
            boolean hasState,
            boolean hasBlockEntity,
            List<TakenData> taken,
            List<ItemEntity> ownDrops,
            MutableBoolean dropped) {
        boolean hasData() {
            return hasState || hasBlockEntity;
        }
    }
}
