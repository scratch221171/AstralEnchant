package net.scratch221171.astralenchant.compat.thermal;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.scratch221171.astralenchant.compat.thermal.handler.ThermalEngineeringHandler;

public class ThermalCompat {
    public static void registerThermalEvents() {
        // 土地の保護などで取り消されたときに動かないよう、最後に呼ばれるようにする
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, ThermalEngineeringHandler::onRightClickBlock);
    }
}
