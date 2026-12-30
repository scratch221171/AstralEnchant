package net.scratch221171.astralenchant.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vex;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.entity.Familiar;

public class AEEntityTypes {
    public static final DeferredRegister<EntityType<?>> REGISTER =
            DeferredRegister.create(Registries.ENTITY_TYPE, Constants.MODID);

    /** 大きさなどは{@link EntityType#VEX}と同じ */
    public static final DeferredHolder<EntityType<?>, EntityType<Familiar>> FAMILIAR =
            REGISTER.register(ID.FAMILIAR, () -> EntityType.Builder.<Familiar>of(Familiar::new, MobCategory.MONSTER)
                    .fireImmune()
                    .sized(0.4F, 0.8F)
                    .eyeHeight(0.51875F)
                    .passengerAttachments(0.7375F)
                    .ridingOffset(0.04F)
                    .clientTrackingRange(8)
                    .notInPeaceful()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, ModUtils.loc(ID.FAMILIAR))));

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
        eventBus.addListener(AEEntityTypes::registerAttributes);
    }

    /** 自分では敵を探し直さないので、飛び回っている間に見失わないように、バニラの値(16)より広げる */
    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(
                FAMILIAR.get(),
                Vex.createAttributes().add(Attributes.FOLLOW_RANGE, 32).build());
    }
}
