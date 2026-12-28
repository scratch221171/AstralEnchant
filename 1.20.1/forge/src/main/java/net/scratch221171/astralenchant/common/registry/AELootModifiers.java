package net.scratch221171.astralenchant.common.registry;

import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.loot.MysticRemnantsLootModifier;

public class AELootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> REGISTER =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Constants.MODID);
    public static final RegistryObject<Codec<MysticRemnantsLootModifier>> MYSTIC_REMNANTS =
            REGISTER.register("mystic_remnants_loot_modifier", () -> MysticRemnantsLootModifier.CODEC);

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
