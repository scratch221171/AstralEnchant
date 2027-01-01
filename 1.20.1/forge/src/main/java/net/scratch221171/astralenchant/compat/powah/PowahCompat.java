package net.scratch221171.astralenchant.compat.powah;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.scratch221171.astralenchant.compat.powah.handler.PowahEngineeringHandler;

public class PowahCompat {
    public static void registerPowahEvents() {
        // 土地の保護などで取り消されたときに動かないよう、最後に呼ばれるようにする
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, PowahEngineeringHandler::onRightClickBlock);
    }
}
