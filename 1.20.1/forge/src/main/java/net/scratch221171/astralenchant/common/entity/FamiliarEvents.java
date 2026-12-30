package net.scratch221171.astralenchant.common.entity;

import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scratch221171.astralenchant.Constants;

@Mod.EventBusSubscriber(modid = Constants.MODID)
public class FamiliarEvents {
    /** アイアンゴーレムは、ぶつかった敵を{@code canAttack}を調べずに狙う */
    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (Familiar.isIgnoredBy(event.getEntity(), event.getNewTarget())) {
            event.setCanceled(true);
        }
    }
}
