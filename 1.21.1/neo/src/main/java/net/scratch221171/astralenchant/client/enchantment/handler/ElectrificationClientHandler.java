package net.scratch221171.astralenchant.client.enchantment.handler;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;

public class ElectrificationClientHandler {

    public static void insertEnergyLine(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        int capacity = ElectrificationHandler.getCapacity(ElectrificationHandler.getLevel(stack));
        if (capacity <= 0) return;
        event.getToolTip()
                .add(Component.translatable(
                                "item.stored_energy",
                                format(ElectrificationHandler.getStoredEnergy(stack, capacity)),
                                format(capacity))
                        .withStyle(ChatFormatting.GRAY));
    }

    private static Component format(int energy) {
        return Component.literal(shorten(energy)).withStyle(ChatFormatting.RED);
    }

    /** 満タンでないのに満タンに見えないよう、切り捨てる */
    private static String shorten(int energy) {
        if (energy < 1000) return String.valueOf(energy);
        int exponent = energy < 1_000_000 ? 0 : energy < 1_000_000_000 ? 1 : 2;
        long tenths = energy * 10L / (long) Math.pow(1000, exponent + 1);
        String fraction = tenths % 10 == 0 ? "" : "." + tenths % 10;
        return tenths / 10 + fraction + "kMG".charAt(exponent);
    }
}
