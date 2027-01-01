package net.scratch221171.astralenchant.compat.powah.handler;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.astralenchant.compat.BorrowedWrench;

public class PowahEngineeringHandler {
    private static final BorrowedWrench WRENCH = new BorrowedWrench("powah", "wrench");
    /** 設定、接続、回転の順 */
    private static final int MODES = 3;

    /** しゃがんだときの取り外しは、Powahがタグで判定している */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getEntity().isShiftKeyDown() && WRENCH.canUse(event)) {
            WRENCH.use(event, PowahEngineeringHandler::useAnyMode);
        }
    }

    /** ツールではモードを切り替えられないので、クリックしたブロックに使えるモードを探す */
    private static InteractionResult useAnyMode(UseOnContext context) {
        ItemStack wrench = context.getItemInHand();
        for (int mode = 0; mode < MODES; mode++) {
            wrench.getOrCreateTagElement("PowahWrenchNBT").putInt("WrenchMode", mode);
            InteractionResult result = wrench.onItemUseFirst(context);
            if (result != InteractionResult.PASS) return result;
        }
        return InteractionResult.PASS;
    }
}
