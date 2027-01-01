package net.scratch221171.astralenchant.compat.powah;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.scratch221171.astralenchant.compat.powah.handler.PowahEngineeringHandler;

public class PowahCompat {
    public static void registerPowahEvents() {
        // 土地の保護などで取り消されたときに動かないよう、最後に呼ばれるようにする
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, PowahEngineeringHandler::onRightClickBlock);
    }
}
