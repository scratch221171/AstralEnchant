package net.scratch221171.astralenchant.client.item.handler;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.scratch221171.astralenchant.client.item.renderer.ExtraDurabilityBarDecorator;
import net.scratch221171.astralenchant.client.item.renderer.ProgressBarDecorator;
import net.scratch221171.astralenchant.client.item.renderer.StoredEnergyBarDecorator;
import net.scratch221171.astralenchant.common.component.AEItemData;
import net.scratch221171.astralenchant.common.registry.AEItems;

public class ComponentHandler {

    public static void addComponentDesc(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        var component = AEItemData.getDisabledEnchantments(stack);
        if (component.isEmpty()) return;
        event.getToolTip()
                .add(Component.translatable(
                                "item.disabled_enchantments",
                                component.entries().size())
                        .withStyle(ChatFormatting.DARK_GRAY));
    }

    public static void registerDecorations(RegisterItemDecorationsEvent event) {
        event.register(AEItems.BUDDING_ARCANIUM_INGOT.get(), new ProgressBarDecorator());
        for (Item item : ForgeRegistries.ITEMS) {
            if (item != Items.AIR) {
                event.register(item, new ExtraDurabilityBarDecorator());
                event.register(item, new StoredEnergyBarDecorator());
            }
        }
    }
}
