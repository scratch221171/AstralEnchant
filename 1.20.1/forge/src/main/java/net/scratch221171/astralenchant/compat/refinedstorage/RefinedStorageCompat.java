package net.scratch221171.astralenchant.compat.refinedstorage;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.scratch221171.astralenchant.compat.refinedstorage.handler.RefinedStorageEngineeringHandler;

public class RefinedStorageCompat {
    public static void registerRefinedStorageEvents() {
        // 土地の保護などで取り消されたときに動かないよう、最後に呼ばれるようにする
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, RefinedStorageEngineeringHandler::onRightClickBlock);
    }
}
