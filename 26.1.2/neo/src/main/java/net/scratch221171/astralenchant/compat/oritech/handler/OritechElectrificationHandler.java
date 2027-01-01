package net.scratch221171.astralenchant.compat.oritech.handler;

import java.util.Arrays;
import java.util.List;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.scratch221171.astralenchant.Constants;

public class OritechElectrificationHandler {
    private static final String RAILGUN = "rearth.oritech.item.tools.EndericRailgunItem";
    private static final List<String> MINING_METHODS = List.of("processBlockBreaking", "finishBlockBreaking");

    /** Oritechの更新で採掘のメソッドが変わると、Mixinは何も言わずに外れるので、ログで知らせる */
    public static void warnIfRailgunChanged(ServerAboutToStartEvent event) {
        try {
            Class<?> railgun = Class.forName(RAILGUN, false, OritechElectrificationHandler.class.getClassLoader());
            List<String> found = Arrays.stream(railgun.getDeclaredMethods())
                    .map(method -> method.getName())
                    .toList();
            if (found.containsAll(MINING_METHODS)) return;
        } catch (ClassNotFoundException | LinkageError e) {
            Constants.LOGGER.debug("Could not check {}", RAILGUN, e);
        }
        Constants.LOGGER.warn("Electrification does not affect mining with Oritech's railgun: {} has changed", RAILGUN);
    }
}
