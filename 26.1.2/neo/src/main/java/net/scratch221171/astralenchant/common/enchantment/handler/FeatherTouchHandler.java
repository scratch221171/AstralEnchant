package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;

public class FeatherTouchHandler {

    private static final double OWN_DROP_RANGE = 1.5;
    private static final Map<Key, CachedDrop> CACHE = new HashMap<>();

    public static void createStack(BreakBlockEvent event) {
        var player = event.getPlayer();
        if (!(player.level() instanceof ServerLevel level)) return;
        var pos = event.getPos();
        var state = event.getState();

        AEUtil.getEnchantmentHolder(AEEnchantments.FEATHER_TOUCH).ifPresent(holder -> {
            if (player.getMainHandItem().getEnchantmentLevel(holder) <= 0) return;

            // 複数ブロックのもの(ドアやベッド)を除外する
            if (checkBlockState(state, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER)
                    || checkBlockState(state, BlockStateProperties.BED_PART, BedPart.FOOT)) return;

            // クリエイティブや適正ツールでない場合はBlockDropsEventが発火しない。
            // ここで止めないと、下のsetRemoved()によって中身ごと消滅する
            if (player.hasInfiniteMaterials() || !state.canHarvestBlock(level, pos, player)) return;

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
                removeUpperHalf(state, level, pos, saved);
                hasData = true;
                hasBlockEntity = true;

                level.sendParticles(
                        ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER,
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        20,
                        0.3,
                        0.3,
                        0.3,
                        0);
            } else {
                stack = new ItemStack(state.getBlock());
                // 粉雪は設置すると空のバケツが返ってくるので、バケツ入りでドロップすると無限に増やせてしまう
                if (stack.isEmpty() || stack.getItem() instanceof SolidBucketItem) return;
            }

            boolean saveBlockState = ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_STATE.getAsBoolean();
            if (player.isShiftKeyDown() && saveBlockState) {
                var properties = BlockItemStateProperties.EMPTY;
                for (var property : state.getProperties()) {
                    properties = properties.with(property, state);
                }
                stack.set(DataComponents.BLOCK_STATE, properties);
                hasData = true;

                level.sendParticles(
                        ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER_OMINOUS,
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        20,
                        0.3,
                        0.3,
                        0.3,
                        0);
            }

            CACHE.put(
                    new Key(level.dimension(), pos),
                    new CachedDrop(state.getBlock(), stack, hasData, hasBlockEntity, new ArrayList<>()));
        });
    }

    /**
     * 通常のドロップとは別に、壊れるときに自分でアイテムを落とすブロックがある。
     * 二重に落とさないように、回収中のブロックがあった場所に出たそのブロックのアイテムを覚えておく。
     */
    public static void recordOwnDrop(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || CACHE.isEmpty()) return;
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
        var picked = state.getCloneItemStack(pos, level, true, player);
        var block = state.getBlock();
        if (picked.isEmpty() || isItemOf(picked, block) || block.asItem() == Items.AIR) return picked;
        return new ItemStack(block);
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
     * 上下2段のブロックには、両方の段がブロックエンティティを持つものがある。
     * 上段だけ残すと、それが壊れるときに本体の登録まで消されてしまう(Waystonesのウェイストーンなど)ので、一緒に取り除く。
     * ただし、下段にない中身を上段が持っている場合は、消滅させないように残しておく
     */
    private static void removeUpperHalf(BlockState state, ServerLevel level, BlockPos pos, CompoundTag lower) {
        if (!checkBlockState(state, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER)) return;
        var upperPos = pos.above();
        var upperState = level.getBlockState(upperPos);
        var upper = level.getBlockEntity(upperPos);
        if (upper == null || !upperState.is(state.getBlock())) return;

        var data = upper.saveCustomOnly(level.registryAccess());
        data.keySet().removeIf(key -> data.get(key).equals(lower.get(key)));
        if (!data.isEmpty()) {
            var empty = upper.getType().create(upperPos, upperState);
            if (empty == null) return;
            var emptyData = empty.saveCustomOnly(level.registryAccess());
            data.keySet().removeIf(key -> data.get(key).equals(emptyData.get(key)));
        }
        if (data.isEmpty()) level.removeBlockEntity(upperPos);
    }

    /** ブロックと同じmodが登録したコンポーネントかどうか。バニラのものは含めない */
    private static boolean isOwnComponent(DataComponentType<?> type, BlockState state) {
        var id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
        if (id == null || id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) return false;
        return id.getNamespace()
                .equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace());
    }

    public static void setDrop(BlockDropsEvent event) {
        var cached = CACHE.remove(new Key(event.getLevel().dimension(), event.getPos()));
        if (cached == null) return;

        // ブロックが自分で落とした分は空の状態のものなので、中身を保存したアイテムに置き換える
        if (cached.hasBlockEntity()) {
            cached.ownDrops().forEach(ItemEntity::discard);
        } else if (!cached.ownDrops().isEmpty()) {
            return;
        }

        // 保存するデータがなく、通常のドロップにブロック自身が含まれているならそのまま使う
        // (二重ハーフブロックや複数本のろうそくが1個に減るのを防ぐ)
        if (!cached.hasData()
                && event.getDrops().stream()
                        .anyMatch(drop -> drop.getItem().is(cached.stack().getItem()))) return;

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

    // 何らかの理由でBlockDropsEventが発火しなかった場合の保険(メモリリーク防止)
    public static void clearCache(ServerTickEvent.Post event) {
        CACHE.clear();
    }

    static <T extends Comparable<T>> boolean checkBlockState(BlockState state, Property<T> property, T value) {
        return state.hasProperty(property) && state.getValue(property) == value;
    }

    record Key(ResourceKey<Level> level, BlockPos pos) {}

    /**
     * @param hasData ブロックエンティティかブロック状態を保存しているか
     * @param hasBlockEntity ブロックエンティティを保存しているか
     * @param ownDrops ブロックが自分で落としたアイテム
     */
    record CachedDrop(
            Block block, ItemStack stack, boolean hasData, boolean hasBlockEntity, List<ItemEntity> ownDrops) {}
}
