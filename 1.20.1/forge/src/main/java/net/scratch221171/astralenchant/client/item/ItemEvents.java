package net.scratch221171.astralenchant.client.item;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.client.item.handler.ComponentHandler;
import net.scratch221171.astralenchant.client.item.handler.DescTooltipHandler;

public final class ItemEvents {
    private ItemEvents() {}

    @Mod.EventBusSubscriber(modid = Constants.MODID, value = Dist.CLIENT)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void onItemTooltip(ItemTooltipEvent e) {
            DescTooltipHandler.addDesc(e);
            ComponentHandler.addComponentDesc(e);
        }
    }

    @Mod.EventBusSubscriber(modid = Constants.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void onRegisterItemDecorations(RegisterItemDecorationsEvent e) {
            ComponentHandler.registerDecorations(e);
        }
    }
}
