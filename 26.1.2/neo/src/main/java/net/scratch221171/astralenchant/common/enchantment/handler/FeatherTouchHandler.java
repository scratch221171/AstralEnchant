package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;

public class FeatherTouchHandler {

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
            BlockEntity be = level.getBlockEntity(pos);
            boolean saveBlockEntity = ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_ENTITY.getAsBoolean();
            if (be != null && saveBlockEntity) {
                stack = state.getCloneItemStack(pos, level, true, player);
                // アイテムを持たないブロックは通常のドロップに任せる(ItemStack.EMPTYは共有なので書き込んではいけない)
                if (stack.isEmpty()) return;
                saveBlockEntity(stack, be, state, level, pos, player);
                be.setRemoved();
                hasData = true;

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

            CACHE.put(new Key(level.dimension(), pos), new CachedDrop(stack, hasData));
        });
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

    /** hasData: ブロックエンティティかブロック状態を保存しているか */
    record CachedDrop(ItemStack stack, boolean hasData) {}
}
