package net.scratch221171.astralenchant.compat.immersiveengineering;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.scratch221171.astralenchant.compat.immersiveengineering.handler.ImmersiveEngineeringEngineeringHandler;

public class ImmersiveEngineeringCompat {
    public static void registerImmersiveEngineeringEvents() {
        // 土地の保護などで取り消されたときに動かないよう、最後に呼ばれるようにする
        MinecraftForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, ImmersiveEngineeringEngineeringHandler::onRightClickBlock);
    }
}
