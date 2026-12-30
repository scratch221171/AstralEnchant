package net.scratch221171.astralenchant.compat.curios;

import net.neoforged.neoforge.common.NeoForge;
import net.scratch221171.astralenchant.compat.curios.handler.CuriosEssenceOfEnchantmentHandler;
import net.scratch221171.astralenchant.compat.curios.handler.CuriosExpanseHandler;

public class CuriosCompat {
    public static void registerCuriosEvents() {
        NeoForge.EVENT_BUS.addListener(CuriosEssenceOfEnchantmentHandler::addCurioAttribute);
        NeoForge.EVENT_BUS.addListener(CuriosExpanseHandler::addModifier);
        NeoForge.EVENT_BUS.addListener(CuriosExpanseHandler::onCurioChange);
        NeoForge.EVENT_BUS.addListener(CuriosExpanseHandler::onSlotsUpdate);
        NeoForge.EVENT_BUS.addListener(CuriosExpanseHandler::onJoinLevel);
        NeoForge.EVENT_BUS.addListener(CuriosExpanseHandler::onTickPre);
    }
}
