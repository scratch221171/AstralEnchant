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
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jspecify.annotations.Nullable;

public class FeatherTouchHandler {

    private static final double OWN_DROP_RANGE = 1.5;
    private static final int MACHINE_RANGE = 5;
    /** 複数の部品でできている場合は、すべての部品の位置に同じものを入れる */
    private static final Map<Key, CachedDrop> CACHE = new HashMap<>();

    private static final List<Broken> BROKEN = new ArrayList<>();
    /** ブロックエンティティからデータを取り出したもの */
    private static final List<CachedDrop> TAKEN = new ArrayList<>();

    private static final Set<Key> DROPPED = new HashSet<>();
    /** ブロックが自分で落としたアイテムと区別するために覚えておく */
    private static final Set<ItemEntity> NORMAL_DROPS = new HashSet<>();
    /** 部品と本体の両方が落ちて増えないように、自分自身を落としたブロックと、普段は何も落とさないのにアイテムにした部品を覚えておく */
    private static final List<SelfDrop> SELF_DROPS = new ArrayList<>();

    private static final List<PartDrop> PART_DROPS = new ArrayList<>();

    /** 最後に中身を差し替えたイベントと、そのとき落としたアイテム */
    private static @Nullable BlockDropsEvent savedDrops;

    private static @Nullable ItemEntity savedDrop;

    public static void createStack(BlockEvent.BreakEvent event) {
        var player = event.getPlayer();
        if (!(player.level() instanceof ServerLevel level)) return;
        var pos = event.getPos().immutable();
        var state = event.getState();
        if (state.is(AETags.Blocks.FEATHER_TOUCH_IGNORED)) return;

        AEUtil.getEnchantmentHolder(AEEnchantments.FEATHER_TOUCH).ifPresent(holder -> {
            if (player.getMainHandItem().getEnchantmentLevel(holder) <= 0) return;

            // ドロップの処理まで進まないので、ここで止めないと、下のsetRemoved()によって中身ごと消滅する
            if (player.hasInfiniteMaterials() || !state.canHarvestBlock(level, pos, player)) return;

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
            if (machine == null) saveDrop(state, level, pos, player);
        });
    }

    /** データを保存できないブロックでサーバーを落とさないように、その場合は通常のドロップに任せる */
    private static void saveDrop(BlockState brokenState, ServerLevel level, BlockPos brokenPos, Player player) {
        var taken = new ArrayList<TakenData>();
        try {
            saveDrop(brokenState, level, brokenPos, player, taken);
        } catch (RuntimeException e) {
            Constants.LOGGER.error("Could not save the data of {} at {}", brokenState, brokenPos, e);
            taken.forEach(data -> putBack(data, ItemStack.EMPTY));
        }
    }

    /** 複数の部品でできたものは、どこを壊しても、アイテムから置かれる部品を保存する */
    private static void saveDrop(
            BlockState brokenState, ServerLevel level, BlockPos brokenPos, Player player, List<TakenData> taken) {
        var parts = BlockParts.find(brokenState, level, brokenPos, player);
        var pos = parts.main();
        var state = parts.states().get(pos);

        ItemStack stack;
        boolean hasBlockEntity = false;
        BlockEntity be = level.getBlockEntity(pos);
        boolean saveBlockEntity = ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_ENTITY.getAsBoolean();
        if (be != null && saveBlockEntity) {
            stack = getBlockStack(state, level, pos, player);
            var empty = saveEmpty(be, state, level);
            // ItemStack.EMPTYは共有なので書き込んではいけない
            if (stack.isEmpty() || empty == null || placesOtherData(stack, be)) return;
            saveBlockEntity(stack, be, state, level, pos, player);
            keepUnrestoredData(stack, be, state, level);
            var saved = be.saveCustomOnly(level.registryAccess());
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
            spawnParticles(level, brokenPos, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER);
        } else {
            stack = new ItemStack(state.getBlock());
            // 粉雪は設置すると空のバケツが返ってくるので、バケツ入りでドロップすると無限に増やせてしまう
            if (stack.isEmpty() || stack.getItem() instanceof SolidBucketItem) return;
        }

        boolean saveBlockState = ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_STATE.getAsBoolean();
        boolean hasState = player.isShiftKeyDown() && saveBlockState;
        if (hasState) {
            saveBlockState(stack, state, List.of());
            spawnParticles(level, brokenPos, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER_OMINOUS);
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
    }

    private static void saveBlockState(ItemStack stack, BlockState state, List<Property<?>> ignored) {
        var properties = BlockItemStateProperties.EMPTY;
        for (var property : state.getProperties()) {
            if (ignored.contains(property)) continue;
            properties = properties.with(property, state);
        }
        stack.set(DataComponents.BLOCK_STATE, properties);
    }

    private static void spawnParticles(ServerLevel level, BlockPos pos, ParticleOptions particle) {
        level.sendParticles(particle, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0);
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
     * ブロックエンティティの中身を抜き取ってしまうブロックもある(Oritechの小型蓄電器など)
     */
    private static List<ItemStack> getDrops(
            BlockState state, ServerLevel level, BlockPos pos, @Nullable BlockEntity be, ItemStack tool) {
        var data = trySave(be, level);
        var drops = BlockParts.probe(() -> Block.getDrops(state, level, pos, be, null, tool));
        if (data != null && hasLostData(data, trySave(be, level))) be.loadCustomOnly(data, level.registryAccess());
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

    @Nullable private static CompoundTag trySave(@Nullable BlockEntity be, ServerLevel level) {
        if (be == null) return null;
        try {
            return be.saveCustomOnly(level.registryAccess());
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
     * 通常のドロップとは別に、壊れるときに自分でアイテムを落とすブロックがあるので、二重に落とさないように覚えておく。
     * 中身は既に取り出した後で、落ちたものは空なので、中身を保存したアイテムに置き換える
     */
    public static void recordOwnDrop(EntityJoinLevelEvent event) {
        if (BlockParts.cancelProbedDrop(event)) return;
        if (event.getLevel().isClientSide || CACHE.isEmpty() && PART_DROPS.isEmpty()) return;
        if (!(event.getEntity() instanceof ItemEntity drop) || NORMAL_DROPS.contains(drop)) return;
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
                .anyMatch(part -> part.drop().isAddedToLevel()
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

    /**
     * 同じ種類のコンポーネントが複数の場所にある場合は、次の順で優先する。
     * <p>
     * 1. ブロックエンティティ自身が書き出す値(collectImplicitComponents)
     * <p>
     * 2. getCloneItemStackが設定した値
     * <p>
     * 3. 通常のドロップに付く値(modが設置時にアイテムから読み込む値など)
     * <p>
     * 4. {@link BlockEntity#components()}に残っている値。設置時のまま更新されず、FEや液体のような中身を表す値を書き戻すと増殖するので、
     * ブロック自身のものは使わない
     */
    private static void saveBlockEntity(
            ItemStack stack, BlockEntity be, BlockState state, ServerLevel level, BlockPos pos, Player player) {
        var placed = be.components();
        be.setComponents(DataComponentMap.EMPTY);
        try {
            be.saveToItem(stack, level.registryAccess());
        } finally {
            be.setComponents(placed);
        }

        var saved = stack.getComponentsPatch();
        stack.applyComponents(placed.filter(type -> saved.get(type) == null && !isOwnComponent(type, state)));
        getDrops(state, level, pos, be, ItemStack.EMPTY).stream()
                .filter(drop -> drop.is(stack.getItem()))
                .findFirst()
                .ifPresent(drop ->
                        stack.applyComponents(drop.getComponentsPatch().forget(type -> saved.get(type) != null)));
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
            return empty.saveCustomOnly(level.registryAccess());
        } catch (RuntimeException e) {
            // ワールドに置かれていないと保存できないだけかもしれない
            empty.setLevel(level);
        }
        try {
            return empty.saveCustomOnly(level.registryAccess());
        } catch (RuntimeException e) {
            Constants.LOGGER.debug("Could not save an empty {}", state, e);
            return null;
        }
    }

    /** 設置しても元に戻らない値もあるので、実際に復元してみて、戻らなかったものだけを元の形のまま残す */
    private static void keepUnrestoredData(ItemStack stack, BlockEntity be, BlockState state, ServerLevel level) {
        try {
            var missing = findUnrestoredData(stack, be, state, level);
            if (missing.isEmpty()) return;

            // 設置するときはコンポーネントから読み込むのに、保存するときに付け忘れているmodもある
            var complete = stack.copy();
            complete.applyComponents(collectOwnComponents(be)
                    .filter(type -> stack.getComponentsPatch().get(type) == null));
            var stillMissing = findUnrestoredData(complete, be, state, level);
            if (stillMissing.size() < missing.size()) {
                stack.applyComponents(complete.getComponentsPatch());
                missing = stillMissing;
            }
            if (missing.isEmpty()) return;
            var data = getBlockEntityData(stack);
            for (var key : missing.getAllKeys()) data.put(key, missing.get(key));
            BlockItem.setBlockEntityData(stack, be.getType(), data);
        } catch (RuntimeException e) {
            // ワールドに置かれていないと動かないブロックは確かめようがないので、本来の保存方法に任せる
            Constants.LOGGER.debug("Could not verify the saved data of {}", state, e);
        }
    }

    private static CompoundTag findUnrestoredData(
            ItemStack stack, BlockEntity be, BlockState state, ServerLevel level) {
        var registries = level.registryAccess();
        var saved = getBlockEntityData(stack);
        var missing = be.saveCustomOnly(registries);
        var copy = be.getType().create(be.getBlockPos(), state);
        if (copy == null) return new CompoundTag();
        // 設置するときと同じように、初期値に重ねて読み込む
        copy.loadCustomOnly(copy.saveCustomOnly(registries).merge(saved), registries);
        copy.applyComponentsFromItemStack(stack);
        var restored = copy.saveCustomOnly(registries);
        missing.getAllKeys().removeIf(key -> missing.get(key).equals(restored.get(key)));
        return missing;
    }

    private static CompoundTag getBlockEntityData(ItemStack stack) {
        return stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY)
                .copyTag();
    }

    private static DataComponentMap collectOwnComponents(BlockEntity be) {
        var placed = be.components();
        be.setComponents(DataComponentMap.EMPTY);
        var own = be.collectComponents();
        be.setComponents(placed);
        return own;
    }

    /**
     * 部品のデータの写しを他の部品も持っていると、それが壊れるときに登録まで消されてしまう(Waystonesのウェイストーンなど)。
     * ただし、写しにない中身を持っている場合は、消滅させないように残しておく
     */
    private static void removeCopiedData(ServerLevel level, BlockPos pos, CompoundTag saved, List<TakenData> taken) {
        var be = level.getBlockEntity(pos);
        if (be == null) return;

        var original = be.saveCustomOnly(level.registryAccess());
        var data = original.copy();
        data.getAllKeys().removeIf(key -> data.get(key).equals(saved.get(key)));
        if (!data.isEmpty()) {
            try {
                var empty = be.getType().create(pos, be.getBlockState());
                if (empty == null) return;
                var emptyData = empty.saveCustomOnly(level.registryAccess());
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

    /** 前提modが用意したコンポーネントや、汎用のcustom_dataに中身を入れているmodもある */
    private static boolean isOwnComponent(DataComponentType<?> type, BlockState state) {
        var id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
        var owner = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace();
        if (id == null || owner.equals(ResourceLocation.DEFAULT_NAMESPACE)) return false;
        if (type == DataComponents.CUSTOM_DATA) return true;
        if (id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)) return false;
        return id.getNamespace().equals(owner)
                || ModList.get()
                        .getModContainerById(owner)
                        .filter(mod -> mod.getModInfo().getDependencies().stream()
                                .anyMatch(dependency -> dependency.getModId().equals(id.getNamespace())))
                        .isPresent();
    }

    public static void setDrop(BlockDropsEvent event) {
        if (BROKEN.isEmpty()) return;
        replaceDrop(event);
        NORMAL_DROPS.addAll(event.getDrops());
    }

    /** 独自にドロップを作り直すmodとの互換用 */
    public static boolean hasSavedDrop(BlockDropsEvent event) {
        return savedDrops == event;
    }

    /** 他のmodがドロップを計算し直すと、中身のないアイテムに戻ってしまう */
    public static void keepSavedDrop(BlockDropsEvent event) {
        if (savedDrops != event || savedDrop == null || event.getDrops().contains(savedDrop)) return;
        var stack = savedDrop.getItem();
        var others = event.getDrops().stream()
                .filter(drop -> !stack.isEmpty() && drop.getItem().is(stack.getItem()))
                .toList();
        if (others.isEmpty()
                || others.stream().anyMatch(drop -> ItemStack.isSameItemSameComponents(drop.getItem(), stack))) return;
        others.get(0).setItem(stack);
    }

    private static void replaceDrop(BlockDropsEvent event) {
        var key = new Key(event.getLevel().dimension(), event.getPos());
        var saved = CACHE.get(key);
        if (saved != null
                && !event.getState().is(saved.block())
                && event.getDrops().stream()
                        .noneMatch(drop -> drop.getItem().is(saved.stack().getItem()))) {
            // 壊れた後に、置き換わった先のブロック(空気など)のドロップまで出すmodがある
            return;
        }
        DROPPED.add(key);
        if (event.getLevel().getBlockState(event.getPos()) == event.getState()) {
            if (!CACHE.containsKey(key)) saveLinkedDrop(event);
            skipEmptyParts(event.getLevel(), event.getPos(), event.getState().getBlock());
        }
        var cached = CACHE.remove(key);
        boolean isLinked = event.getTool().isEmpty();
        var block = event.getState().getBlock();
        if (event.getDrops().stream().anyMatch(drop -> isItemOf(drop.getItem(), block))) {
            SELF_DROPS.add(new SelfDrop(key, block, isLinked));
            boolean isCollected = discardPartDrops(key, block, isLinked);
            if (isCollected && (cached == null || !cached.hasBlockEntity())) {
                event.getDrops().removeIf(drop -> isItemOf(drop.getItem(), block));
                return;
            }
        }
        if (cached == null) return;

        var item = cached.stack().getItem();
        boolean dropsItself =
                event.getDrops().stream().anyMatch(drop -> drop.getItem().is(item));
        boolean isBrokenPart = event.getPos().equals(cached.pos());
        if (cached.hasBlockEntity() && !cached.ownDrops().isEmpty()) {
            // 中身が入っているのは最初の1個だけ
            cached.ownDrops().stream().skip(1).forEach(ItemEntity::discard);
            if (!dropsItself && !isBrokenPart) return;
            event.getDrops().clear();
            event.setDroppedExperience(0);
            savedDrops = event;
            return;
        }
        if (cached.dropped().isTrue()) {
            event.getDrops().removeIf(drop -> drop.getItem().is(item));
            savedDrops = event;
            return;
        }
        // 壊された部品ではなく、連動して壊れた部品がアイテムを落とすブロックもある
        if (!dropsItself && !isBrokenPart) return;
        boolean isForcedPart = !dropsItself && !cached.hasBlockEntity();
        if (isForcedPart && SELF_DROPS.stream().anyMatch(self -> self.isWholeOf(cached, key, isLinked))) return;
        cached.dropped().setTrue();
        if (!cached.hasBlockEntity() && !cached.ownDrops().isEmpty()) return;

        // 二重ハーフブロックや複数本のろうそくが1個に減るのを防ぐ
        if (!cached.hasData() && dropsItself) return;

        useMainPart(cached, event.getLevel());
        savedDrops = event;
        event.getDrops().clear();
        event.setDroppedExperience(0);
        var drop = new ItemEntity(
                event.getLevel(),
                event.getPos().getX() + 0.5,
                event.getPos().getY() + 0.5,
                event.getPos().getZ() + 0.5,
                cached.stack());
        event.getDrops().add(drop);
        savedDrop = drop;
        if (isForcedPart) PART_DROPS.add(new PartDrop(cached, key, drop, isLinked));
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
                .anyMatch(part -> part.drop().isRemoved() || !part.drop().isAddedToLevel());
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
        if (!main.equals(cached.pos()) && !hasItems(cached)) cached.stack().remove(DataComponents.BLOCK_ENTITY_DATA);
    }

    private static boolean hasItems(CachedDrop cached) {
        return cached.taken().stream()
                .anyMatch(taken -> taken.be() instanceof Container container && !container.isEmpty());
    }

    /** 既に取り除かれた後だと中身が散らばっているかもしれないので、まだワールドにあるものだけを対象にする */
    private static void saveLinkedDrop(BlockDropsEvent event) {
        var level = event.getLevel();
        var pos = event.getPos().immutable();
        var state = event.getState();
        boolean dropsItself = event.getDrops().stream().anyMatch(drop -> isItemOf(drop.getItem(), state.getBlock()));
        if (event.getDrops().isEmpty()) return;

        for (var broken : BROKEN) {
            if (!broken.level().equals(level.dimension())
                    || !state.is(broken.block())
                    || broken.pos().equals(pos)
                    || !broken.pos().closerThan(pos, MACHINE_RANGE * 2)) continue;
            if (dropsItself || broken.isDroplessPart()) saveDrop(state, level, pos, broken.player());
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

    // ドロップの処理まで進まなかったものが残り続けるのを防ぐ
    public static void clearCache(ServerTickEvent.Post event) {
        var unused = TAKEN.stream().filter(cached -> cached.dropped().isFalse()).toList();
        TAKEN.clear();
        CACHE.clear();
        BROKEN.clear();
        savedDrops = null;
        savedDrop = null;
        DROPPED.clear();
        NORMAL_DROPS.clear();
        SELF_DROPS.clear();
        PART_DROPS.clear();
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
            be.loadCustomOnly(taken.data(), level.registryAccess());
            be.setComponents(old.components());
            level.setBlockEntity(be);
        } catch (RuntimeException e) {
            Constants.LOGGER.error("Could not restore the data of {} at {}", state, pos, e);
        }
    }

    /** シュルカーボックスのように、普段から中身ごとアイテムになるもの */
    private static boolean dropsWithContents(BlockEntity be, ItemStack stack, ServerLevel level) {
        return getDrops(be.getBlockState(), level, be.getBlockPos(), be, ItemStack.EMPTY).stream()
                .filter(drop -> drop.is(stack.getItem()))
                .map(ItemStack::getComponentsPatch)
                .anyMatch(patch -> patch.get(DataComponents.CONTAINER) != null
                        || patch.get(DataComponents.BLOCK_ENTITY_DATA) != null);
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
