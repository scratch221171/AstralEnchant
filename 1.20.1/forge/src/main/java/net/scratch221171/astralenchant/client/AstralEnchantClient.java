package net.scratch221171.astralenchant.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.scratch221171.astralenchant.client.gui.screen.EnchantersWorkbenchScreen;
import net.scratch221171.astralenchant.common.registry.AEMenuTypes;
import net.scratch221171.astralenchant.compat.appleskin.AppleSkinCompat;

public final class AstralEnchantClient {
    private AstralEnchantClient() {}

    public static void init() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(AstralEnchantClient::clientSetup);
        if (ModList.get().isLoaded("appleskin")) {
            AppleSkinCompat.registerAppleSkinClientEvents();
        }
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(
                () -> MenuScreens.register(AEMenuTypes.ENCHANTERS_WORKBENCH.get(), EnchantersWorkbenchScreen::new));
    }
}
