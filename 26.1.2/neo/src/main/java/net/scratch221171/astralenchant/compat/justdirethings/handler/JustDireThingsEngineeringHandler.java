package net.scratch221171.astralenchant.compat.justdirethings.handler;

import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.astralenchant.compat.BorrowedWrench;

public class JustDireThingsEngineeringHandler {
    private static final BorrowedWrench WRENCH = new BorrowedWrench("justdirethings", "ferricore_wrench");

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (WRENCH.canUse(event)) {
            WRENCH.use(event, context -> context.getItemInHand().useOn(context));
        }
    }
}
