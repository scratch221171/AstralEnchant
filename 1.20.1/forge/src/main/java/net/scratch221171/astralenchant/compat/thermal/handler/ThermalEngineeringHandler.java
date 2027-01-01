package net.scratch221171.astralenchant.compat.thermal.handler;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.astralenchant.compat.BorrowedWrench;

public class ThermalEngineeringHandler {
    private static final BorrowedWrench WRENCH = new BorrowedWrench("thermal", "wrench");

    /** 回転はThermalがタグで判定しているが、取り外しはレンチの側にしかない */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().isShiftKeyDown() && WRENCH.canUse(event)) {
            WRENCH.use(event, context -> context.getItemInHand().onItemUseFirst(context));
        }
    }
}
