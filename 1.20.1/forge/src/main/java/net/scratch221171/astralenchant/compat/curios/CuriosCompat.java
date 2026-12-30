package net.scratch221171.astralenchant.compat.curios;

import net.minecraftforge.common.MinecraftForge;
import net.scratch221171.astralenchant.compat.curios.handler.CuriosEssenceOfEnchantmentHandler;
import net.scratch221171.astralenchant.compat.curios.handler.CuriosExpanseHandler;

public class CuriosCompat {
    public static void registerCuriosEvents() {
        MinecraftForge.EVENT_BUS.addListener(CuriosEssenceOfEnchantmentHandler::addCurioAttribute);
        MinecraftForge.EVENT_BUS.addListener(CuriosExpanseHandler::addModifier);
        MinecraftForge.EVENT_BUS.addListener(CuriosExpanseHandler::onCurioChange);
        MinecraftForge.EVENT_BUS.addListener(CuriosExpanseHandler::onSlotsUpdate);
        MinecraftForge.EVENT_BUS.addListener(CuriosExpanseHandler::onJoinLevel);
        MinecraftForge.EVENT_BUS.addListener(CuriosExpanseHandler::onServerTick);
    }
}
