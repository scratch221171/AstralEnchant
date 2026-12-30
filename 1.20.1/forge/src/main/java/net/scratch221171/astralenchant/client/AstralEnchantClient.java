package net.scratch221171.astralenchant.client;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.VexRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.scratch221171.astralenchant.client.gui.screen.EnchantersWorkbenchScreen;
import net.scratch221171.astralenchant.common.registry.AEEntityTypes;
import net.scratch221171.astralenchant.common.registry.AEMenuTypes;
import net.scratch221171.astralenchant.compat.appleskin.AppleSkinCompat;

public final class AstralEnchantClient {
    private AstralEnchantClient() {}

    public static void init() {
        var modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(AstralEnchantClient::clientSetup);
        modEventBus.addListener(AstralEnchantClient::registerRenderers);
        if (ModList.get().isLoaded("appleskin")) {
            AppleSkinCompat.registerAppleSkinClientEvents();
        }
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(
                () -> MenuScreens.register(AEMenuTypes.ENCHANTERS_WORKBENCH.get(), EnchantersWorkbenchScreen::new));
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AEEntityTypes.FAMILIAR.get(), VexRenderer::new);
    }
}
