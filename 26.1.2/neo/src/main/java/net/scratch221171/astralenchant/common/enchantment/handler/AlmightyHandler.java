package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AECriteriaTriggers;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;

public class AlmightyHandler {
    private static final List<Block> SAMPLE_BLOCKS =
            List.of(Blocks.STONE, Blocks.DIRT, Blocks.OAK_LOG, Blocks.HAY_BLOCK);

    // lv4は万能、lv1~3はティアのみ引き上げ
    public static boolean isAlmightyCorrectTool(ItemStack tool, BlockState state) {
        int level = AEUtil.getEnchantmentLevel(AEEnchantments.ALMIGHTY, tool);
        if (level <= 0) return false;
        if (isBrokenToolSpeed(tool.getItem().getDestroySpeed(tool, state))) return false;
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

    /** 素材(Tier)はアイテムに残らないため、「このタグのブロックを正しく掘れる」というルールの速度から求める */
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

    /** 壊れても無くならないツールは、壊れている間は素手より遅くなる。0は別の意味で使うmodがあるので除く */
    public static boolean isBrokenToolSpeed(float speed) {
        return speed > 0 && speed < 1.0F;
    }

    /** ティアを持たないツールや、素材ごとに速度を変えているツールもあるため、代表的なブロックを掘る速さからも求める */
    private static float getOwnSpeed(ItemStack tool) {
        float speed = Math.max(getMaterialSpeed(tool), 1.0F);
        for (var block : SAMPLE_BLOCKS) {
            speed = Math.max(speed, tool.getItem().getDestroySpeed(tool, block.defaultBlockState()));
        }
        return speed;
    }

    public static boolean isMiningTool(ItemStack stack) {
        if (AEUtil.getEnchantmentLevel(AEEnchantments.ALMIGHTY, stack) > 0) return true;
        for (var block : SAMPLE_BLOCKS) {
            if (stack.getDestroySpeed(block.defaultBlockState()) > 1.0F) return true;
        }
        return false;
    }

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

    public static float modifyDestroySpeed(float hardness, BlockState state, ItemStack tool) {
        // 採掘中は毎tick呼ばれるので、普通のブロックは真っ先に抜ける
        if (hardness >= 0 || state.getBlock() instanceof GameMasterBlock) return hardness;
        if (!ServerConfig.EnchantmentSettings.Almighty.CAN_BREAK_UNBREAKABLE.getAsBoolean()) return hardness;

        int level = AEUtil.getEnchantmentLevel(AEEnchantments.ALMIGHTY, tool);
        if (level < 4) return hardness;

        return (float) ServerConfig.EnchantmentSettings.Almighty.UNBREAKABLE_BLOCK_HARDNESS.getAsDouble();
    }

    public static void triggerAdvancement(BreakBlockEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.isCreative()) return;
        BlockState state = event.getState();
        float hardness = state.getDestroySpeed(event.getLevel(), event.getPos());
        if (hardness >= 0 || modifyDestroySpeed(hardness, state, player.getMainHandItem()) < 0) return;
        AECriteriaTriggers.BREAK_UNBREAKABLE.get().trigger(player);
    }
}
