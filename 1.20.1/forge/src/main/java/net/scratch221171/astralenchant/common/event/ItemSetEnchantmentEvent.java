package net.scratch221171.astralenchant.common.event;

import java.util.Collections;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

/**
 * Fired whenever the enchantments of an item stack are about to be added, replaced or removed.
 * Canceling the event keeps the current enchantments.
 * <p>
 * It is not fired when the raw NBT is replaced directly ({@link ItemStack#setTag}).
 */
@Cancelable
public class ItemSetEnchantmentEvent extends Event {
    private final ItemStack stack;
    private final Map<Enchantment, Integer> enchantments;

    /**
     * @param stack the item stack whose enchantments are about to be changed
     * @param enchantments all enchantments the item will have after the event
     */
    public ItemSetEnchantmentEvent(ItemStack stack, Map<Enchantment, Integer> enchantments) {
        this.stack = stack;
        this.enchantments = Collections.unmodifiableMap(enchantments);
    }

    public ItemStack getStack() {
        return stack;
    }

    public Map<Enchantment, Integer> getEnchantments() {
        return enchantments;
    }
}
