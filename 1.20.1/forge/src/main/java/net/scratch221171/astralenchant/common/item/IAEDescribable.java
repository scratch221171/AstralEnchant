package net.scratch221171.astralenchant.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface IAEDescribable {

    @Nullable default String getDescKey(ItemStack stack) {
        return null;
    }

    default Object[] getDescArgs(ItemStack stack) {
        return new Object[0];
    }

    default Style getDescStyle(ItemStack stack) {
        return Style.EMPTY.withColor(ChatFormatting.DARK_GRAY).withItalic(true);
    }

    default int getDescInsertIndex(ItemStack stack, List<Component> currentTooltip) {
        return currentTooltip.size();
    }
}
