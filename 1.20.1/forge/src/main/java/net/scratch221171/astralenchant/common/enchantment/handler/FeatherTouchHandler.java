package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.HashMap;
import java.util.Map;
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
import net.minecraftforge.event.level.BlockEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import org.jetbrains.annotations.Nullable;

public class FeatherTouchHandler {
    private static final String ITEMS_KEY = "Items";
    private static final String FORGE_CAPS_KEY = "ForgeCaps";
    private static final Map<Key, CachedDrop> CACHE = new HashMap<>();

    public static void createStack(BlockEvent.BreakEvent event) {
        var player = event.getPlayer();
        if (!(player.level() instanceof ServerLevel level)) return;
        if (AEUtil.getEnchantmentLevel(AEEnchantments.FEATHER_TOUCH, player.getMainHandItem()) <= 0) return;

        var pos = event.getPos();
        var state = event.getState();
        // 複数ブロックのもの(ドアやベッド)を除外する
        if (checkBlockState(state, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER)
                || checkBlockState(state, BlockStateProperties.BED_PART, BedPart.FOOT)) return;
        // クリエイティブや適正ツールでない場合はドロップの処理まで進まない。
        // ここで止めないと、下のsetRemoved()によって中身ごと消滅する
        if (player.getAbilities().instabuild || !state.canHarvestBlock(level, pos, player)) return;

        ItemStack stack;
        boolean hasData = false;
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null && ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_ENTITY.getAsBoolean()) {
            var hitResult = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            stack = state.getCloneItemStack(hitResult, level, pos, player);
            // アイテムを持たないブロックは通常のドロップに任せる(ItemStack.EMPTYは共有なので書き込んではいけない)
            if (stack.isEmpty()) return;
            saveBlockEntity(stack, be, state, level, pos, player);
            be.setRemoved();
            hasData = true;
            spawnParticles(level, pos, ParticleTypes.SMALL_FLAME);
        } else {
            stack = new ItemStack(state.getBlock());
            // 粉雪は設置すると空のバケツが返ってくるので、バケツ入りでドロップすると無限に増やせてしまう
            if (stack.isEmpty() || stack.getItem() instanceof SolidBucketItem) return;
        }

        if (player.isShiftKeyDown() && ServerConfig.EnchantmentSettings.FeatherTouch.SAVE_BLOCK_STATE.getAsBoolean()) {
            var properties = new CompoundTag();
            for (var property : state.getProperties()) {
                properties.putString(property.getName(), getValueName(state, property));
            }
            stack.addTagElement(BlockItem.BLOCK_STATE_TAG, properties);
            hasData = true;
            spawnParticles(level, pos, ParticleTypes.SOUL_FIRE_FLAME);
        }
        // 1.20.1の経験値はドロップとは別に、このイベントの値で決まる
        event.setExpToDrop(0);
        CACHE.put(new Key(level.dimension(), pos.immutable()), new CachedDrop(stack, hasData));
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
        BlockItem.setBlockEntityData(stack, be.getType(), data);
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
        if (CACHE.isEmpty() || !(level instanceof ServerLevel serverLevel)) return false;
        var cached = CACHE.remove(new Key(level.dimension(), pos));
        if (cached == null) return false;

        // 保存するデータがなく、通常のドロップにブロック自身が含まれているならそのまま使う
        // (二重ハーフブロックや複数本のろうそくが1個に減るのを防ぐ)
        if (!cached.hasData()
                && Block.getDrops(state, serverLevel, pos, be, entity, tool).stream()
                        .anyMatch(drop -> drop.is(cached.stack().getItem()))) return false;

        level.addFreshEntity(
                new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, cached.stack()));
        state.spawnAfterBreak(serverLevel, pos, tool, false);
        return true;
    }

    // 何らかの理由でドロップの処理まで進まなかった場合の保険(メモリリーク防止)
    public static void clearCache() {
        CACHE.clear();
    }

    private static <T extends Comparable<T>> String getValueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    static <T extends Comparable<T>> boolean checkBlockState(BlockState state, Property<T> property, T value) {
        return state.hasProperty(property) && state.getValue(property) == value;
    }

    record Key(ResourceKey<Level> level, BlockPos pos) {}

    /** hasData: ブロックエンティティかブロック状態を保存しているか */
    record CachedDrop(ItemStack stack, boolean hasData) {}
}
