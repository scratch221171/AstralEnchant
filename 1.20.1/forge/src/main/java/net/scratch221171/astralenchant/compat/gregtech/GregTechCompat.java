package net.scratch221171.astralenchant.compat.gregtech;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.scratch221171.astralenchant.compat.gregtech.handler.GregTechEngineeringHandler;

public class GregTechCompat {
    public static void registerGregTechEvents() {
        // 土地の保護などで取り消されたときに動かないよう、最後に呼ばれるようにする
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, GregTechEngineeringHandler::onRightClickBlock);
    }
}
