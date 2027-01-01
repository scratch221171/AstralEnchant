package net.scratch221171.astralenchant.compat.oritech;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.scratch221171.astralenchant.compat.oritech.handler.OritechElectrificationHandler;
import net.scratch221171.astralenchant.compat.oritech.handler.OritechEngineeringHandler;

public class OritechCompat {
    public static void registerOritechEvents() {
        // 土地の保護などで取り消されたときに動かないよう、最後に呼ばれるようにする
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, OritechEngineeringHandler::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(OritechElectrificationHandler::warnIfRailgunChanged);
    }
}
