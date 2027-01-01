package net.scratch221171.astralenchant.common.registry;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;

public class AECriteriaTriggers {
    public static final PlayerTrigger LAST_STAND = new PlayerTrigger(ModUtils.loc(ID.LAST_STAND)),
            BREAK_UNBREAKABLE = new PlayerTrigger(ModUtils.loc(ID.BREAK_UNBREAKABLE));

    public static void register() {
        CriteriaTriggers.register(LAST_STAND);
        CriteriaTriggers.register(BREAK_UNBREAKABLE);
    }
}
