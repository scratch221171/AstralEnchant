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
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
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
    /** 回収中のブロック。複数の部品でできている場合は、すべての部品の位置に同じものを入れる */
    private static final Map<Key, CachedDrop> CACHE = new HashMap<>();
    /** このtickにフェザータッチで壊されたブロック */
    private static final List<Broken> BROKEN = new ArrayList<>();
    /** このtickにドロップの処理が行われた位置 */
    private static final Set<Key> DROPPED = new HashSet<>();
    /** 通常の処理で落ちるアイテム。ブロックが自分で落としたものと区別するために覚えておく */
    private static final Set<ItemEntity> NORMAL_DROPS = new HashSet<>();

    public static void createStack(BreakBlockEvent event) {
        var player = event.getPlayer();
        if (!(player.level() instanceof ServerLevel level)) return;
        var pos = event.getPos().immutable();
        var state = event.getState();
        if (state.is(AETags.Blocks.FEATHER_TOUCH_IGNORED)) return;

        AEUtil.getEnchantmentHolder(AEEnchantments.FEATHER_TOUCH).ifPresent(holder -> {
            if (player.getMainHandItem().getEnchantmentLevel(holder) <= 0) return;

            // クリエイティブや適正ツールでない場合はBlockDropsEventが発火しない。
            // ここで止めないと、下のsetRemoved()によって中身ごと消滅する
            if (player.hasInfiniteMaterials() || !state.canHarvestBlock(level, pos, player)) return;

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
            if (machine == null) saveDrop(state, level, pos, player);
        });
    }

    /** ブロックをアイテムに保存する。複数の部品でできたものは、どこを壊しても、アイテムから置かれる部品を保存する */
    private static void saveDrop(BlockState brokenState, ServerLevel level, BlockPos brokenPos, Player player) {
        var parts = BlockParts.find(brokenState, level, brokenPos, player);
        var pos = parts.main();
        var state = parts.states().get(pos);

        ItemStack stack;
        boolean hasData = false;
        boolean hasBlockEntity = false;
        BlockEntity be = level.getBlockEntity(pos);
        boolean saveBlockEntity = ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_ENTITY.getAsBoolean();
        if (be != null && saveBlockEntity) {
            stack = getBlockStack(state, level, pos, player);
            // アイテムを持たないブロックは通常のドロップに任せる(ItemStack.EMPTYは共有なので書き込んではいけない)
            if (stack.isEmpty()) return;
            saveBlockEntity(stack, be, state, level, pos, player);
            keepUnrestoredData(stack, be, state, level);
            var saved = be.saveCustomOnly(level.registryAccess());
            // setRemoved()だけでは、ゲームイベントの受信登録が残ってしまう(回収したスカルクカタリストが復活するなど)
            level.removeBlockEntity(pos);
            parts.states().keySet().forEach(part -> removeCopiedData(level, part, saved));
            hasData = true;
            hasBlockEntity = true;
            spawnParticles(level, brokenPos, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER);
        } else {
            stack = new ItemStack(state.getBlock());
            // 粉雪は設置すると空のバケツが返ってくるので、バケツ入りでドロップすると無限に増やせてしまう
            if (stack.isEmpty() || stack.getItem() instanceof SolidBucketItem) return;
        }

        boolean saveBlockState = ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_STATE.getAsBoolean();
        var connected = Map.of(brokenPos, brokenState);
        if (player.isShiftKeyDown() && saveBlockState) {
            saveBlockState(stack, state, List.of());
            if (parts.states().size() == 1) connected = BlockParts.findConnected(brokenState, level, brokenPos);
            hasData = true;
            spawnParticles(level, brokenPos, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER_OMINOUS);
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
        var drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos), player, player.getMainHandItem());
        if (drops.stream().anyMatch(drop -> isItemOf(drop, block) || isItemOf(drop, machine))) return null;
        // 近くに本体がなければ、上に置かれた品物などを返しているだけ
        boolean isPart = BlockPos.findClosestMatch(pos, MACHINE_RANGE, MACHINE_RANGE, near -> level.getBlockState(near)
                        .is(machine))
                .isPresent();
        return isPart ? machine : null;
    }

    /**
     * 通常のドロップとは別に、壊れるときに自分でアイテムを落とすブロックがある。
     * 二重に落とさないように、回収中のブロックがあった場所に出たそのブロックのアイテムを覚えておく。
     */
    public static void recordOwnDrop(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || CACHE.isEmpty()) return;
        if (!(event.getEntity() instanceof ItemEntity drop) || NORMAL_DROPS.contains(drop)) return;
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
        var drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos), player, player.getMainHandItem());
        boolean isDisguised =
                picked.getItem() instanceof BlockItem && drops.stream().allMatch(drop -> drop.is(picked.getItem()));
        return isDisguised ? ItemStack.EMPTY : new ItemStack(block);
    }

    private static ItemStack pickBlock(BlockState state, ServerLevel level, BlockPos pos, Player player) {
        return state.getCloneItemStack(pos, level, true, player);
    }

    private static boolean isItemOf(ItemStack stack, Block block) {
        return stack.is(block.asItem()) || stack.getItem() instanceof BlockItem item && item.getBlock() == block;
    }

    /**
     * ブロックエンティティの今の状態を、そのままアイテムに保存する。
     * <p>
     * 本体のデータはすべてBLOCK_ENTITY_DATAに入る。コンポーネントは、同じ種類が複数の場所にある場合に次の順で優先する。
     * <p>
     * 1. ブロックエンティティ自身が書き出す値(collectImplicitComponents)
     * <p>
     * 2. getCloneItemStackが設定した値
     * <p>
     * 3. {@link BlockEntity#components()}に残っている値。設置時のまま更新されないので、上の二つにないものだけを使う
     **/
    private static void saveBlockEntity(
            ItemStack stack, BlockEntity be, BlockState state, ServerLevel level, BlockPos pos, Player player) {
        var placed = be.components();
        be.setComponents(DataComponentMap.EMPTY);
        try (var reporter = new ProblemReporter.ScopedCollector(be.problemPath(), Constants.LOGGER)) {
            var output = TagValueOutput.createWithContext(reporter, level.registryAccess());
            be.saveCustomOnly(output);
            be.removeComponentsFromTag(output);
            BlockItem.setBlockEntityData(stack, be.getType(), output);
            stack.applyComponents(be.collectComponents());
        }
        be.setComponents(placed);

        var saved = stack.getComponentsPatch();
        var leftover = placed.filter(type -> saved.getPatch(type) == null);
        stack.applyComponents(leftover.filter(type -> !isOwnComponent(type, state)));

        // ブロックと同じmodのコンポーネントは、OritechのFEや液体のように中身を表す値かもしれない。
        // 空になったブロックに設置時の値を書き戻すと増殖するので、通常のドロップにも引き継がれるものだけを保存する
        var own = leftover.filter(type -> isOwnComponent(type, state));
        if (own.isEmpty()) return;
        Block.getDrops(state, level, pos, be, player, player.getMainHandItem()).stream()
                .filter(drop -> drop.is(stack.getItem()))
                .findFirst()
                .ifPresent(drop -> stack.applyComponents(drop.getComponents().filter(own::has)));
    }

    /**
     * コンポーネントに移された値の中には、設置しても元に戻らないものがある(コンポーネントから中身を受け取れない容器など)。
     * 実際に復元してみて、戻らなかった値だけを元の形のまま残す
     */
    private static void keepUnrestoredData(ItemStack stack, BlockEntity be, BlockState state, ServerLevel level) {
        var registries = level.registryAccess();
        var saved = stack.has(DataComponents.BLOCK_ENTITY_DATA)
                ? stack.get(DataComponents.BLOCK_ENTITY_DATA).copyTagWithoutId()
                : new CompoundTag();
        var missing = be.saveCustomOnly(registries);
        missing.keySet().removeIf(key -> missing.get(key).equals(saved.get(key)));
        if (missing.isEmpty()) return;

        try (var reporter = new ProblemReporter.ScopedCollector(be.problemPath(), Constants.LOGGER)) {
            var copy = be.getType().create(be.getBlockPos(), state);
            if (copy == null) return;
            copy.loadCustomOnly(TagValueInput.create(reporter, registries, saved));
            copy.applyComponentsFromItemStack(stack);
            var restored = copy.saveCustomOnly(registries);
            missing.keySet().removeIf(key -> missing.get(key).equals(restored.get(key)));
        } catch (RuntimeException e) {
            // ワールドに置かれていないと動かないブロックは確かめようがないので、本来の保存方法に任せる
            Constants.LOGGER.debug("Could not verify the saved data of {}", state, e);
            return;
        }
        if (missing.isEmpty()) return;
        missing.keySet().forEach(key -> saved.put(key, missing.get(key)));
        stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(be.getType(), saved));
    }

    /**
     * 複数の部品でできたブロックには、保存した部品のデータの写しを、他の部品も持っているものがある。
     * 写しを残すと、それが壊れるときに登録まで消されてしまう(Waystonesのウェイストーンなど)ので、一緒に取り除く。
     * ただし、写しにない中身を持っている場合は、消滅させないように残しておく
     */
    private static void removeCopiedData(ServerLevel level, BlockPos pos, CompoundTag saved) {
        var be = level.getBlockEntity(pos);
        if (be == null) return;

        var data = be.saveCustomOnly(level.registryAccess());
        data.keySet().removeIf(key -> data.get(key).equals(saved.get(key)));
        if (!data.isEmpty()) {
            var empty = be.getType().create(pos, be.getBlockState());
            if (empty == null) return;
            var emptyData = empty.saveCustomOnly(level.registryAccess());
            data.keySet().removeIf(key -> data.get(key).equals(emptyData.get(key)));
        }
        if (data.isEmpty()) level.removeBlockEntity(pos);
    }

    /** ブロックと同じmodが登録したコンポーネントかどうか。バニラのものは含めない */
    private static boolean isOwnComponent(DataComponentType<?> type, BlockState state) {
        var id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
        if (id == null || id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) return false;
        return id.getNamespace()
                .equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace());
    }

    public static void setDrop(BlockDropsEvent event) {
        if (BROKEN.isEmpty()) return;
        replaceDrop(event);
        NORMAL_DROPS.addAll(event.getDrops());
    }

    private static void replaceDrop(BlockDropsEvent event) {
        var key = new Key(event.getLevel().dimension(), event.getPos());
        DROPPED.add(key);
        if (event.getLevel().getBlockState(event.getPos()) == event.getState()) {
            if (!CACHE.containsKey(key)) saveLinkedDrop(event);
            skipEmptyParts(event.getLevel(), event.getPos(), event.getState().getBlock());
        }
        var cached = CACHE.remove(key);
        if (cached == null) return;

        var item = cached.stack().getItem();
        boolean dropsItself =
                event.getDrops().stream().anyMatch(drop -> drop.getItem().is(item));
        // ブロックが自分で落とした分は空の状態のものなので、中身を保存したアイテムに置き換える
        if (cached.hasBlockEntity()) cached.ownDrops().forEach(ItemEntity::discard);
        // 複数の部品でできたものは、全体で1個だけ落とす
        if (cached.dropped().isTrue()) {
            event.getDrops().removeIf(drop -> drop.getItem().is(item));
            return;
        }
        // 壊された部品ではなく、連動して壊れた部品がアイテムを落とすブロックもある
        if (!dropsItself && !event.getPos().equals(cached.pos())) return;
        cached.dropped().setTrue();
        if (!cached.hasBlockEntity() && !cached.ownDrops().isEmpty()) return;

        // 保存するデータがなく、通常のドロップにブロック自身が含まれているならそのまま使う
        // (二重ハーフブロックや複数本のろうそくが1個に減るのを防ぐ)
        if (!cached.hasData() && dropsItself) return;

        useMainState(cached, event.getLevel());
        event.getDrops().clear();
        event.setDroppedExperience(0);
        event.getDrops()
                .add(new ItemEntity(
                        event.getLevel(),
                        event.getPos().getX() + 0.5,
                        event.getPos().getY() + 0.5,
                        event.getPos().getZ() + 0.5,
                        cached.stack()));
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
    private static void saveLinkedDrop(BlockDropsEvent event) {
        var level = event.getLevel();
        var pos = event.getPos().immutable();
        var state = event.getState();
        if (event.getDrops().stream().noneMatch(drop -> isItemOf(drop.getItem(), state.getBlock()))) return;

        for (var broken : BROKEN) {
            if (!broken.level().equals(level.dimension())
                    || !state.is(broken.block())
                    || broken.pos().equals(pos)
                    || !broken.pos().closerThan(pos, MACHINE_RANGE * 2)) continue;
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

    // 何らかの理由でBlockDropsEventが発火しなかった場合の保険(メモリリーク防止)
    public static void clearCache(ServerTickEvent.Post event) {
        CACHE.clear();
        BROKEN.clear();
        DROPPED.clear();
        NORMAL_DROPS.clear();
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
