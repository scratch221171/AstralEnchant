package net.scratch221171.astralenchant.compat.refinedstorage.handler;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.astralenchant.compat.BorrowedWrench;

public class RefinedStorageEngineeringHandler {
    private static final BorrowedWrench WRENCH = new BorrowedWrench("refinedstorage", "wrench");

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (WRENCH.canUse(event)) {
            WRENCH.use(event, context -> context.getItemInHand().onItemUseFirst(context));
        }
    }
}
