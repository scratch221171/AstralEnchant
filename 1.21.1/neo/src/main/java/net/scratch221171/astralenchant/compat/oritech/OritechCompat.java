package net.scratch221171.astralenchant.compat.oritech;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.compat.oritech.handler.OritechElectrificationHandler;
import net.scratch221171.astralenchant.compat.oritech.handler.OritechEngineeringHandler;

public class OritechCompat {
    public static void registerOritechEvents() {
        if (hasWrench()) {
            // 土地の保護などで取り消されたときに動かないよう、最後に呼ばれるようにする
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, OritechEngineeringHandler::onRightClickBlock);
        } else {
            Constants.LOGGER.warn("This version of Oritech is not supported by the Engineering enchantment");
        }
        NeoForge.EVENT_BUS.addListener(OritechElectrificationHandler::warnIfRailgunChanged);
    }

    private static boolean hasWrench() {
        ClassLoader loader = OritechCompat.class.getClassLoader();
        try {
            Class.forName("rearth.oritech.item.tools.Wrench", false, loader).getField("ACTION_COOLDOWN");
            Class.forName("rearth.oritech.item.tools.Wrench$Wrenchable", false, loader);
            Class.forName("rearth.oritech.init.ItemContent", false, loader).getField("WRENCH");
            Class.forName("rearth.oritech.init.SoundContent", false, loader).getField("WRENCH_TURN");
            return true;
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }
}
