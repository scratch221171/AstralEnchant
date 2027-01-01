package net.scratch221171.astralenchant.compat.immersiveengineering.handler;

import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.scratch221171.astralenchant.compat.BorrowedWrench;

public class ImmersiveEngineeringEngineeringHandler {
    private static final BorrowedWrench HAMMER = new BorrowedWrench("immersiveengineering", "hammer");

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!HAMMER.canUse(event)) return;
        HAMMER.use(event, ImmersiveEngineeringEngineeringHandler::useHammer);
        // 本物のハンマーは、しゃがんでいてもブロック側の処理を呼ぶ
        if (!event.isCanceled()) event.setUseBlock(Event.Result.ALLOW);
    }

    private static InteractionResult useHammer(UseOnContext context) {
        ItemStack hammer = context.getItemInHand();
        // マルチブロックの組み立ては対象外なので、組み立ててよいものを空にしておく
        hammer.getOrCreateTag().put("multiblockPermission", new ListTag());
        return hammer.onItemUseFirst(context);
    }
}
