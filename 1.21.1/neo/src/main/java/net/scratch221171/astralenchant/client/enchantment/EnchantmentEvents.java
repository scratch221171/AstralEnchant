package net.scratch221171.astralenchant.client.enchantment;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.client.enchantment.handler.AffinityClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.CurseOfIgnoranceClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.ElectrificationClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.EssenceOfEnchantmentClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.NullificationClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.OverMendingClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.OverloadClientHandler;

@EventBusSubscriber(modid = Constants.MODID)
public class EnchantmentEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void onItemTooltip(ItemTooltipEvent event) {
        EssenceOfEnchantmentClientHandler.shine(event);
        OverloadClientHandler.rainbowColor(event);
        NullificationClientHandler.fade(event);
        AffinityClientHandler.fuse(event);
        OverMendingClientHandler.insertExtraDurabilityLine(event);
        ElectrificationClientHandler.insertEnergyLine(event);
        CurseOfIgnoranceClientHandler.makeUnreadable(event);
    }
}
