package net.scratch221171.astralenchant.common.registry;

import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.inventory.EnchantersWorkbenchMenu;

public class AEMenuTypes {
    public static final DeferredRegister<MenuType<?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Constants.MODID);
    public static final RegistryObject<MenuType<EnchantersWorkbenchMenu>> ENCHANTERS_WORKBENCH = REGISTER.register(
            ID.ENCHANTERS_WORKBENCH, () -> new MenuType<>(EnchantersWorkbenchMenu::new, FeatureFlags.VANILLA_SET));

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
