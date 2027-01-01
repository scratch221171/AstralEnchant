package net.scratch221171.astralenchant.compat.powah.handler;

import com.mojang.serialization.JavaOps;
import java.util.List;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.astralenchant.compat.BorrowedWrench;

public class PowahEngineeringHandler {
    private static final BorrowedWrench WRENCH = new BorrowedWrench("powah", "wrench");
    private static final ResourceLocation MODE = ResourceLocation.fromNamespaceAndPath("powah", "wrench_mode");
    private static final List<String> MODES = List.of("config", "link", "rotate");

    /** しゃがんだときの取り外しは、Powahがタグで判定している */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getEntity().isShiftKeyDown() && WRENCH.canUse(event)) {
            WRENCH.use(event, PowahEngineeringHandler::useAnyMode);
        }
    }

    /** ツールではモードを切り替えられないので、クリックしたブロックに使えるモードを探す */
    private static InteractionResult useAnyMode(UseOnContext context) {
        ItemStack wrench = context.getItemInHand();
        DataComponentType<?> component = BuiltInRegistries.DATA_COMPONENT_TYPE.get(MODE);
        if (component == null) return InteractionResult.PASS;
        for (String mode : MODES) {
            setMode(wrench, component, mode);
            InteractionResult result = wrench.onItemUseFirst(context);
            if (result != InteractionResult.PASS) return result;
        }
        return InteractionResult.PASS;
    }

    private static <T> void setMode(ItemStack wrench, DataComponentType<T> component, String mode) {
        component.codecOrThrow().parse(JavaOps.INSTANCE, mode).ifSuccess(value -> wrench.set(component, value));
    }
}
