package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.List;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;

public class AlmightyHandler {
    // ツールの種類ごとの代表的なブロック
    private static final List<Block> SAMPLE_BLOCKS =
            List.of(Blocks.STONE, Blocks.DIRT, Blocks.OAK_LOG, Blocks.HAY_BLOCK);

    // Almightyによる適正判定のエントリポイント
    // lv4は万能、lv1~3はティアのみ引き上げ
    public static boolean isAlmightyCorrectTool(ItemStack tool, BlockState state) {
        int level = AEUtil.getEnchantmentLevel(AEEnchantments.ALMIGHTY, tool);
        if (level <= 0) return false;
        if (isBrokenToolSpeed(tool.getItem().getDestroySpeed(tool, state))) return false;
        if (level >= 4) return true;

        var virtualTier = virtualTierForLevel(level);
        if (virtualTier == null) return false;

        return !state.is(virtualTier.getIncorrectBlocksForDrops())
                && (ServerConfig.EnchantmentSettings.Almighty.EFFECTIVE_FOR_ALL_BLOCKS.getAsBoolean()
                        || state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                        || state.is(BlockTags.MINEABLE_WITH_AXE)
                        || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                        || state.is(BlockTags.MINEABLE_WITH_HOE));
    }

    private static Tier virtualTierForLevel(int level) {
        return switch (level) {
            case 1 -> Tiers.IRON;
            case 2 -> Tiers.DIAMOND;
            case 3 -> Tiers.NETHERITE;
            default -> null;
        };
    }

    /**
     * 壊れて使えなくなったツールの採掘速度かどうか。
     * 壊れても無くならないツールは、壊れている間は素手より遅くなる。0は別の意味で使うmodがあるので除く。
     */
    public static boolean isBrokenToolSpeed(float speed) {
        return speed > 0 && speed < 1.0F;
    }

    /**
     * そのツール自身の採掘速度。
     * <p>
     * ティアを持たないツールや、素材ごとに速度を変えているツールもあるため、
     * 種類ごとの代表的なブロックを掘る速さからも求める。
     */
    private static float getOwnSpeed(ItemStack tool) {
        float speed =
                tool.getItem() instanceof TieredItem tiered ? tiered.getTier().getSpeed() : 1.0F;
        for (var block : SAMPLE_BLOCKS) {
            speed = Math.max(speed, tool.getItem().getDestroySpeed(tool, block.defaultBlockState()));
        }
        return speed;
    }

    // 破壊速度はツール自体の素材依存
    public static float getVirtualDestroySpeed(ItemStack tool, BlockState state) {
        if (ServerConfig.EnchantmentSettings.Almighty.EFFECTIVE_FOR_ALL_BLOCKS.getAsBoolean()
                || state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                || state.is(BlockTags.MINEABLE_WITH_AXE)
                || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                || state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return getOwnSpeed(tool);
        }
        return 1.0F;
    }

    public static float modifyDestroySpeed(float hardness, BlockState state, Player player) {
        // 採掘中は毎tick呼ばれるので、普通のブロックは真っ先に抜ける
        if (hardness >= 0 || state.getBlock() instanceof GameMasterBlock) return hardness;
        if (!ServerConfig.EnchantmentSettings.Almighty.CAN_BREAK_UNBREAKABLE.getAsBoolean()) return hardness;

        int level = AEUtil.getEnchantmentLevel(AEEnchantments.ALMIGHTY, player.getMainHandItem());
        if (level < 4) return hardness; // lv1~3では岩盤は破壊不可

        return (float) ServerConfig.EnchantmentSettings.Almighty.UNBREAKABLE_BLOCK_HARDNESS.getAsDouble();
    }
}
