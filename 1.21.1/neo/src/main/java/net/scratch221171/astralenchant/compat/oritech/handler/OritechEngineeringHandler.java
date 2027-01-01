package net.scratch221171.astralenchant.compat.oritech.handler;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.astralenchant.compat.BorrowedWrench;
import rearth.oritech.init.ItemContent;
import rearth.oritech.init.SoundContent;
import rearth.oritech.item.tools.Wrench;

public class OritechEngineeringHandler {
    /** パイプの側でも判定しているが、しゃがんでいるときは呼ばれず、押し続けると何度も切り替わる */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!(state.getBlock() instanceof Wrench.Wrenchable wrenchable)
                || !BorrowedWrench.isEngineered(event)
                || event.getItemStack().is(ItemContent.WRENCH)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        ItemCooldowns cooldowns = player.getCooldowns();
        if (event.getLevel().isClientSide || cooldowns.isOnCooldown(ItemContent.WRENCH)) return;
        cooldowns.addCooldown(ItemContent.WRENCH, Wrench.ACTION_COOLDOWN);
        InteractionResult result =
                wrenchable.onWrenchUse(state, event.getLevel(), event.getPos(), player, event.getHand());
        if (result != InteractionResult.SUCCESS) return;
        event.getLevel().playSound(null, player.blockPosition(), SoundContent.WRENCH_TURN, SoundSource.PLAYERS, 1, 1);
    }
}
