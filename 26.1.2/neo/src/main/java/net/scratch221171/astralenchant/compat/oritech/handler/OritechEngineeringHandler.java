package net.scratch221171.astralenchant.compat.oritech.handler;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.compat.BorrowedWrench;
import org.jspecify.annotations.Nullable;

public class OritechEngineeringHandler {
    private static final BorrowedWrench WRENCH = new BorrowedWrench("oritech", "wrench");
    private static final @Nullable Class<?> WRENCHABLE = findWrenchable();

    /** パイプの側でも判定しているが、しゃがんでいるときは呼ばれず、押し続けると何度も切り替わる */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Block block = event.getLevel().getBlockState(event.getPos()).getBlock();
        // レンチは隣のパイプにも使えるので、パイプ以外を右クリックしたときに機械の画面が開かなくなる
        if (WRENCHABLE != null && WRENCHABLE.isInstance(block) && WRENCH.canUse(event)) {
            WRENCH.use(event, context -> context.getItemInHand().useOn(context));
        }
    }

    private static @Nullable Class<?> findWrenchable() {
        try {
            return Class.forName("rearth.oritech.item.tools.Wrench$Wrenchable");
        } catch (ClassNotFoundException e) {
            Constants.LOGGER.warn("This version of Oritech is not supported by the Engineering enchantment");
            return null;
        }
    }
}
