package net.scratch221171.astralenchant.compat.immersiveengineering;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.scratch221171.astralenchant.compat.immersiveengineering.handler.ImmersiveEngineeringEngineeringHandler;

public class ImmersiveEngineeringCompat {
    public static void registerImmersiveEngineeringEvents() {
        // 土地の保護などで取り消されたときに動かないよう、最後に呼ばれるようにする
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ImmersiveEngineeringEngineeringHandler::onRightClickBlock);
    }
}
