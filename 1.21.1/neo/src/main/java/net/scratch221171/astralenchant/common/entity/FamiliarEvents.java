package net.scratch221171.astralenchant.common.entity;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.scratch221171.astralenchant.Constants;

@EventBusSubscriber(modid = Constants.MODID)
public class FamiliarEvents {
    /** アイアンゴーレムは、ぶつかった敵を{@code canAttack}を調べずに狙う */
    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (Familiar.isIgnoredBy(event.getEntity(), event.getNewAboutToBeSetTarget())) {
            event.setCanceled(true);
        }
    }
}
