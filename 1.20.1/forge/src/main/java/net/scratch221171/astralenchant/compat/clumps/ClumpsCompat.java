package net.scratch221171.astralenchant.compat.clumps;

import net.minecraftforge.common.MinecraftForge;
import net.scratch221171.astralenchant.compat.clumps.handler.ClumpsOverMendingHandler;

public class ClumpsCompat {
    public static void registerClumpsEvents() {
        MinecraftForge.EVENT_BUS.addListener(ClumpsOverMendingHandler::onClumpsRepair);
    }
}
