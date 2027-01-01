package net.scratch221171.astralenchant.compat.create.handler;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.scratch221171.astralenchant.common.enchantment.handler.EngineeringHandler;
import net.scratch221171.astralenchant.common.init.AETags;

/** 1.20.1のCreateは、レンチかどうかをItemStackではなくアイテムの種類で判定するので、整備が効かない */
public class CreateEngineeringHandler {
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getUseBlock() == Event.Result.DENY || event.getUseItem() == Event.Result.DENY) return;
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!(state.getBlock() instanceof IWrenchable wrenchable)
                || !player.mayBuild()
                || !event.getLevel().mayInteract(player, event.getPos())) return;
        if (!EngineeringHandler.isWrench(stack, AETags.Items.TOOLS_WRENCH)) return;
        // 本物のレンチは、Createや元のmodに任せる
        if (stack.getItemHolder().is(AETags.Items.TOOLS_WRENCH)) return;

        UseOnContext context = new UseOnContext(player, event.getHand(), event.getHitVec());
        event.setCancellationResult(
                player.isShiftKeyDown()
                        ? wrenchable.onSneakWrenched(state, context)
                        : wrenchable.onWrenched(state, context));
        event.setCanceled(true);
    }
}
