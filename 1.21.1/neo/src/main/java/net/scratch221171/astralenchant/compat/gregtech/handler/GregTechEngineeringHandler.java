package net.scratch221171.astralenchant.compat.gregtech.handler;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.astralenchant.compat.BorrowedWrench;

public class GregTechEngineeringHandler {
    private static final BorrowedWrench WRENCH = new BorrowedWrench("gtceu", "iron_wrench");

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!WRENCH.canUse(event)) return;
        WRENCH.use(event, context -> useWrench(event, context));
        // 本物のレンチは、しゃがんでいてもブロック側の処理を呼ぶ
        if (!event.isCanceled()) event.setUseBlock(TriState.TRUE);
    }

    private static InteractionResult useWrench(PlayerInteractEvent.RightClickBlock event, UseOnContext context) {
        ItemStack wrench = context.getItemInHand();
        // 使い回すので、壊れないようにする
        wrench.setDamageValue(0);
        BlockHitResult hit = event.getHitVec();
        return event.getLevel()
                .getBlockState(event.getPos())
                .useItemOn(wrench, event.getLevel(), event.getEntity(), event.getHand(), hit)
                .result();
    }
}
