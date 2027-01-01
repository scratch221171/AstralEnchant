package net.scratch221171.astralenchant.compat;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.scratch221171.astralenchant.common.enchantment.handler.EngineeringHandler;
import net.scratch221171.astralenchant.common.init.AETags;

/** レンチをタグで判定しないmodのブロックに、整備の付いたツールの代わりに、そのmodのレンチを使う */
public class BorrowedWrench {
    private final ResourceLocation id;
    /** 接続元の位置のように、レンチに残る情報を次に使うときまで持っておく */
    private final Map<Player, ItemStack> wrenches = Collections.synchronizedMap(new WeakHashMap<>());

    public BorrowedWrench(String namespace, String path) {
        id = ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    /** このmodのブロックを、整備の付いたツールで右クリックしたかどうか */
    public boolean canUse(PlayerInteractEvent.RightClickBlock event) {
        BlockState state = event.getLevel().getBlockState(event.getPos());
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals(id.getNamespace())
                && isEngineered(event)
                && getItem() != Items.AIR
                && !event.getItemStack().is(getItem());
    }

    public static boolean isEngineered(PlayerInteractEvent.RightClickBlock event) {
        return event.getUseBlock() != TriState.FALSE
                && event.getUseItem() != TriState.FALSE
                && EngineeringHandler.isWrench(event.getItemStack(), AETags.Items.TOOLS_WRENCH)
                && event.getEntity().mayBuild()
                && event.getLevel().mayInteract(event.getEntity(), event.getPos());
    }

    public void use(PlayerInteractEvent.RightClickBlock event, Function<UseOnContext, InteractionResult> action) {
        Player player = event.getEntity();
        ItemStack tool = event.getItemStack();
        ItemStack wrench = wrenches.computeIfAbsent(player, key -> new ItemStack(getItem()));
        InteractionResult result;
        // modのレンチは、手に持っているアイテムを見ることがある
        hold(player, event.getHand(), wrench);
        try {
            result = action.apply(new UseOnContext(player, event.getHand(), event.getHitVec()));
        } finally {
            hold(player, event.getHand(), tool);
        }
        if (result == InteractionResult.PASS) return;
        event.setCancellationResult(result);
        event.setCanceled(true);
    }

    private Item getItem() {
        return BuiltInRegistries.ITEM.get(id);
    }

    private static void hold(Player player, InteractionHand hand, ItemStack stack) {
        Inventory inventory = player.getInventory();
        inventory.setItem(hand == InteractionHand.MAIN_HAND ? inventory.selected : Inventory.SLOT_OFFHAND, stack);
    }
}
