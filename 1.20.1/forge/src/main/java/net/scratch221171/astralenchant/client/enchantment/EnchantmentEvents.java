package net.scratch221171.astralenchant.client.enchantment;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.client.enchantment.handler.AffinityClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.CurseOfIgnoranceClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.ElectrificationClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.EssenceOfEnchantmentClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.NullificationClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.OverMendingClientHandler;
import net.scratch221171.astralenchant.client.enchantment.handler.OverloadClientHandler;

@Mod.EventBusSubscriber(modid = Constants.MODID, value = Dist.CLIENT)
public class EnchantmentEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemTooltip(ItemTooltipEvent event) {
        EssenceOfEnchantmentClientHandler.shine(event);
        OverloadClientHandler.rainbowColor(event);
        NullificationClientHandler.fade(event);
        AffinityClientHandler.fuse(event);
        OverMendingClientHandler.insertExtraDurabilityLine(event);
        ElectrificationClientHandler.insertEnergyLine(event);
        CurseOfIgnoranceClientHandler.makeUnreadable(event);
    }
}
