package net.scratch221171.astralenchant.common.enchantment.handler;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;

public class AlmightyHandler {

    // Almightyによる適正判定のエントリポイント
    // lv4は万能、lv1~3はティアのみ引き上げ
    public static boolean isAlmightyCorrectTool(ItemStack tool, BlockState state) {
        int level = AEUtil.getEnchantmentLevel(AEEnchantments.ALMIGHTY, tool);
        if (level <= 0) return false;
        if (level >= 4) return true;

        var virtualMaterial = virtualMaterialForLevel(level);
        if (virtualMaterial == null) return false;

        return !state.is(virtualMaterial.incorrectBlocksForDrops())
                && (ServerConfig.EnchantmentSettings.Almighty.EFFECTIVE_FOR_ALL_BLOCKS.getAsBoolean()
                        || state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                        || state.is(BlockTags.MINEABLE_WITH_AXE)
                        || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                        || state.is(BlockTags.MINEABLE_WITH_HOE));
    }

    private static ToolMaterial virtualMaterialForLevel(int level) {
        return switch (level) {
            case 1 -> ToolMaterial.IRON;
            case 2 -> ToolMaterial.DIAMOND;
            case 3 -> ToolMaterial.NETHERITE;
            default -> null;
        };
    }

    /**
     * ツール自体の素材が持つ採掘速度。採掘ツールでなければ0を返す。
     * <p>
     * 素材(Tier)はアイテムに残らないため、「このタグのブロックを正しく掘れる」というルールの速度から求める。
     */
    public static float getMaterialSpeed(ItemStack tool) {
        var component = tool.get(DataComponents.TOOL);
        if (component == null) return 0;
        float speed = 0;
        for (var rule : component.rules()) {
            if (rule.speed().isEmpty() || !rule.correctForDrops().orElse(false)) continue;
            // 剣のクモの巣のように、ブロックを直接指定した特別扱いは素材の速度ではない
            if (rule.blocks().unwrapKey().isEmpty()) continue;
            speed = Math.max(speed, rule.speed().get());
        }
        return speed;
    }

    // 破壊速度はツール自体の素材依存
    public static float getVirtualDestroySpeed(float materialSpeed, BlockState state) {
        if (ServerConfig.EnchantmentSettings.Almighty.EFFECTIVE_FOR_ALL_BLOCKS.getAsBoolean()
                || state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                || state.is(BlockTags.MINEABLE_WITH_AXE)
                || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                || state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return materialSpeed;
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
