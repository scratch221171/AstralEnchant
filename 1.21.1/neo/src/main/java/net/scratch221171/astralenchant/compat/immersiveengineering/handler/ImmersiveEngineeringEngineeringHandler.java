package net.scratch221171.astralenchant.compat.immersiveengineering.handler;

import com.mojang.serialization.JavaOps;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.astralenchant.compat.BorrowedWrench;

public class ImmersiveEngineeringEngineeringHandler {
    private static final BorrowedWrench HAMMER = new BorrowedWrench("immersiveengineering", "hammer");
    private static final ResourceLocation RESTRICTION =
            ResourceLocation.fromNamespaceAndPath("immersiveengineering", "multiblock_restriction");

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!HAMMER.canUse(event)) return;
        HAMMER.use(event, ImmersiveEngineeringEngineeringHandler::useHammer);
        // 本物のハンマーは、しゃがんでいてもブロック側の処理を呼ぶ
        if (!event.isCanceled()) event.setUseBlock(TriState.TRUE);
    }

    /** マルチブロックの組み立ては対象外なので、組み立ててよいものを空にしておく */
    private static InteractionResult useHammer(UseOnContext context) {
        ItemStack hammer = context.getItemInHand();
        DataComponentType<?> restriction = BuiltInRegistries.DATA_COMPONENT_TYPE.get(RESTRICTION);
        if (restriction == null || !forbidMultiblocks(hammer, restriction)) return InteractionResult.PASS;
        return hammer.onItemUseFirst(context);
    }

    private static <T> boolean forbidMultiblocks(ItemStack hammer, DataComponentType<T> restriction) {
        return restriction
                .codecOrThrow()
                .parse(JavaOps.INSTANCE, Map.of("allowed", List.of()))
                .ifSuccess(value -> hammer.set(restriction, value))
                .isSuccess();
    }
}
