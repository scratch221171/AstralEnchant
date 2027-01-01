package net.scratch221171.astralenchant.compat.justdirethings;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.scratch221171.astralenchant.compat.justdirethings.handler.JustDireThingsEngineeringHandler;

public class JustDireThingsCompat {
    public static void registerJustDireThingsEvents() {
        // 土地の保護などで取り消されたときに動かないよう、最後に呼ばれるようにする
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, JustDireThingsEngineeringHandler::onRightClickBlock);
    }
}
