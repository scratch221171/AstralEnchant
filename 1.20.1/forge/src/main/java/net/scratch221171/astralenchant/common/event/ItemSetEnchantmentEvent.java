package net.scratch221171.astralenchant.common.event;

import java.util.Collections;
import java.util.Map;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

/** {@link ItemStack#setTag}などでNBTを直接置き換えたときは発生しない */
@Cancelable
public class ItemSetEnchantmentEvent extends Event {
    private final ItemStack stack;
    private final Map<Enchantment, Integer> enchantments;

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
