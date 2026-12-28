package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;

public class AffinityHandler {
    public static void forceUncanceled(AnvilUpdateEvent event) {
        if (AEUtil.getStoredEnchantmentLevel(AEEnchantments.AFFINITY, event.getRight()) > 0
                || (hasAffinity(event.getLeft()) && event.getRight().is(Items.ENCHANTED_BOOK))) {
            event.setOutput(ItemStack.EMPTY);
            event.setCanceled(false);
        }
    }

    public static boolean hasAffinity(ItemStack stack) {
        return AEUtil.getEnchantmentLevel(AEEnchantments.AFFINITY, stack) > 0;
    }

    public static final class Context {
        private static final ThreadLocal<Deque<ItemStack>> STACK = ThreadLocal.withInitial(ArrayDeque::new);

        private Context() {}

        public static void push(ItemStack stack) {
            STACK.get().push(stack);
        }

        public static void pop() {
            Deque<ItemStack> deque = STACK.get();
            if (!deque.isEmpty()) deque.pop();
        }

        public static boolean isActive() {
            Deque<ItemStack> deque = STACK.get();
            if (deque.isEmpty()) return false;
            return hasAffinity(deque.peek());
        }
    }
}
