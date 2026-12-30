package net.scratch221171.astralenchant.client;

import net.minecraft.util.FastColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.client.entity.FamiliarRenderer;
import net.scratch221171.astralenchant.client.gui.screen.EnchantersWorkbenchScreen;
import net.scratch221171.astralenchant.client.mdk.config.KeyedConfigScreen;
import net.scratch221171.astralenchant.common.registry.AEEntityTypes;
import net.scratch221171.astralenchant.common.registry.AEItems;
import net.scratch221171.astralenchant.common.registry.AEMenuTypes;
import net.scratch221171.astralenchant.compat.appleskin.AppleSkinCompat;

@Mod(value = Constants.MODID, dist = Dist.CLIENT)
public class AstralEnchantClient {
    public AstralEnchantClient(ModContainer container, IEventBus modEventBus) {
        container.registerExtensionPoint(
                IConfigScreenFactory.class,
                (mod, parent) -> new ConfigurationScreen(mod, parent, KeyedConfigScreen::new));

        modEventBus.addListener(this::registerScreens);
        modEventBus.addListener(this::registerRenderers);
        modEventBus.addListener(this::registerItemColors);

        if (ModList.get().isLoaded("appleskin")) {
            AppleSkinCompat.registerAppleSkinClientEvents();
        }
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(AEMenuTypes.ENCHANTERS_WORKBENCH.get(), EnchantersWorkbenchScreen::new);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AEEntityTypes.FAMILIAR.get(), FamiliarRenderer::new);
    }

    private void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                (stack, layer) -> FastColor.ARGB32.opaque(((SpawnEggItem) Items.VEX_SPAWN_EGG).getColor(layer)),
                AEItems.FAMILIAR_SPAWN_EGG);
    }
}
