package net.scratch221171.astralenchant.common.event;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class ItemSetEnchantmentEvent extends Event implements ICancellableEvent {

    private final ItemStack stack;
    private ItemEnchantments enchantments;

    public ItemSetEnchantmentEvent(ItemStack stack, ItemEnchantments enchantments) {
        this.stack = stack;
        this.enchantments = enchantments;
    }

    public ItemStack getStack() {
        return stack;
    }

    public ItemEnchantments getEnchantments() {
        return enchantments;
    }

    public void setEnchantments(ItemEnchantments enchantments) {
        this.enchantments = enchantments;
    }
}
