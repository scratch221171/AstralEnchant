package net.scratch221171.astralenchant.common.registry;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;

public class AEAttributes {
    /** 1.21以降のバニラにある属性。1.20.1には無いので、このmodで用意する。 */
    public static final String BLOCK_BREAK_SPEED_ID = "block_break_speed", SAFE_FALL_DISTANCE_ID = "safe_fall_distance";

    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(ForgeRegistries.ATTRIBUTES, Constants.MODID);
    public static final RegistryObject<Attribute> COOLDOWN_DURATION = create(ID.COOLDOWN_DURATION, 1.0),
            FOOD_LEVEL_CAP_MULTIPLIER = create(ID.FOOD_LEVEL_CAP_MULTIPLIER, 1.0),
            BLOCK_BREAK_SPEED = create(BLOCK_BREAK_SPEED_ID, 1.0),
            SAFE_FALL_DISTANCE = create(SAFE_FALL_DISTANCE_ID, 3.0);

    private static RegistryObject<Attribute> create(String id, double defaultValue) {
        return ATTRIBUTES.register(
                id, () -> new RangedAttribute("attribute.astralenchant." + id, defaultValue, 0.0, 1024.0)
                        .setSyncable(true));
    }

    public static void register(IEventBus eventBus) {
        ATTRIBUTES.register(eventBus);
    }
}
