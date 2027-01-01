package net.scratch221171.astralenchant.common.registry;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.criterion.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;

public class AECriteriaTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> REGISTER =
            DeferredRegister.create(Registries.TRIGGER_TYPE, Constants.MODID);

    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger>
            LAST_STAND = REGISTER.register(ID.LAST_STAND, PlayerTrigger::new),
            BREAK_UNBREAKABLE = REGISTER.register(ID.BREAK_UNBREAKABLE, PlayerTrigger::new);

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
