package net.scratch221171.astralenchant.compat.gregtech.handler;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.scratch221171.astralenchant.compat.BorrowedWrench;

public class GregTechEngineeringHandler {
    private static final BorrowedWrench WRENCH = new BorrowedWrench("gtceu", "iron_wrench");

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!WRENCH.canUse(event)) return;
        WRENCH.use(event, context -> useWrench(event, context));
        // 本物のレンチは、しゃがんでいてもブロック側の処理を呼ぶ
        if (!event.isCanceled()) event.setUseBlock(Event.Result.ALLOW);
    }

    private static InteractionResult useWrench(PlayerInteractEvent.RightClickBlock event, UseOnContext context) {
        // 使い回すので、壊れないようにする
        ItemStack wrench = context.getItemInHand();
        wrench.setDamageValue(0);
        InteractionResult result = wrench.onItemUseFirst(context);
        if (result != InteractionResult.PASS) return result;
        result = event.getLevel()
                .getBlockState(event.getPos())
                .use(event.getLevel(), event.getEntity(), event.getHand(), event.getHitVec());
        return result == InteractionResult.PASS ? wrench.useOn(context) : result;
    }
}
