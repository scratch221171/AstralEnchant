package net.scratch221171.astralenchant.compat.curios;

import net.neoforged.neoforge.common.NeoForge;
import net.scratch221171.astralenchant.compat.curios.handler.CuriosEssenceOfEnchantmentHandler;
import net.scratch221171.astralenchant.compat.curios.handler.CuriosExpanseHandler;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

public class CuriosCompat {
    public static void registerCuriosEvents() {
        NeoForge.EVENT_BUS.addListener(CuriosEssenceOfEnchantmentHandler::addCurioAttribute);
        NeoForge.EVENT_BUS.addListener(CuriosExpanseHandler::addModifier);
        NeoForge.EVENT_BUS.addListener(CurioChangeEvent.Item.class, CuriosExpanseHandler::onCurioChange);
        NeoForge.EVENT_BUS.addListener(CurioChangeEvent.State.class, CuriosExpanseHandler::onCurioChange);
        NeoForge.EVENT_BUS.addListener(CuriosExpanseHandler::onSlotsUpdate);
        NeoForge.EVENT_BUS.addListener(CuriosExpanseHandler::onJoinLevel);
        NeoForge.EVENT_BUS.addListener(CuriosExpanseHandler::onTickPre);
    }
}
