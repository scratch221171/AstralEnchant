package net.scratch221171.astralenchant;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.scratch221171.astralenchant.client.AstralEnchantClient;
import net.scratch221171.astralenchant.common.condition.ConfigCondition;
import net.scratch221171.astralenchant.common.enchantment.EnchantmentToggles;
import net.scratch221171.astralenchant.common.enchantment.WrenchAvailability;
import net.scratch221171.astralenchant.common.recipe.handler.BrewingRecipeHandler;
import net.scratch221171.astralenchant.common.registry.AEAttributes;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AECreativeTabs;
import net.scratch221171.astralenchant.common.registry.AECriteriaTriggers;
import net.scratch221171.astralenchant.common.registry.AEEnchantmentRegistry;
import net.scratch221171.astralenchant.common.registry.AEEntityTypes;
import net.scratch221171.astralenchant.common.registry.AEItems;
import net.scratch221171.astralenchant.common.registry.AELootModifiers;
import net.scratch221171.astralenchant.common.registry.AEMenuTypes;
import net.scratch221171.astralenchant.common.registry.AERecipeSerializers;
import net.scratch221171.astralenchant.compat.clumps.ClumpsCompat;
import net.scratch221171.astralenchant.compat.create.CreateCompat;
import net.scratch221171.astralenchant.compat.curios.CuriosCompat;
import net.scratch221171.astralenchant.compat.gregtech.GregTechCompat;
import net.scratch221171.astralenchant.compat.immersiveengineering.ImmersiveEngineeringCompat;
import net.scratch221171.astralenchant.compat.powah.PowahCompat;
import net.scratch221171.astralenchant.compat.refinedstorage.RefinedStorageCompat;
import net.scratch221171.astralenchant.compat.thermal.ThermalCompat;
import net.scratch221171.astralenchant.config.ModConfigs;
import net.scratch221171.astralenchant.mdk.config.PlatformConfigRegistrar;
import net.scratch221171.astralenchant.mdk.config.VersionedConfigSpec;
import net.scratch221171.astralenchant.network.ModNetworking;

@Mod(Constants.MODID)
public class AstralEnchant {
    public AstralEnchant(FMLJavaModLoadingContext ctx) {
        Constants.LOGGER.debug(Constants.INITIALIZING, ModUtils.loc("1.20.1-forge"));
        PlatformConfigRegistrar.registerAll(ctx, VersionedConfigSpec.bindAll(ModConfigs.ALL));

        IEventBus modEventBus = ctx.getModEventBus();
        modEventBus.addListener(EnchantmentToggles::onConfigLoading);
        modEventBus.addListener(this::registerConditions);
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.addListener(WrenchAvailability::onTagsUpdated);

        AEItems.register(modEventBus);
        AEBlocks.register(modEventBus);
        AEEnchantmentRegistry.register(modEventBus);
        AEMenuTypes.register(modEventBus);
        AEAttributes.register(modEventBus);
        AEEntityTypes.register(modEventBus);
        AERecipeSerializers.register(modEventBus);
        AECreativeTabs.register(modEventBus);
        AELootModifiers.register(modEventBus);

        if (ModList.get().isLoaded("curios")) {
            CuriosCompat.registerCuriosEvents();
        }
        if (ModList.get().isLoaded("clumps")) {
            ClumpsCompat.registerClumpsEvents();
        }
        if (ModList.get().isLoaded("create")) {
            CreateCompat.registerCreateEvents();
        }
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> AstralEnchantClient::init);
        if (ModList.get().isLoaded("gtceu")) {
            GregTechCompat.registerGregTechEvents();
        }
        if (ModList.get().isLoaded("immersiveengineering")) {
            ImmersiveEngineeringCompat.registerImmersiveEngineeringEvents();
        }
        if (ModList.get().isLoaded("thermal")) {
            ThermalCompat.registerThermalEvents();
        }
        if (ModList.get().isLoaded("powah")) {
            PowahCompat.registerPowahEvents();
        }

        if (ModList.get().isLoaded("refinedstorage")) {
            RefinedStorageCompat.registerRefinedStorageEvents();
        }
    }

    // CraftingHelperの登録は、どれか一つのレジストリのタイミングで一度だけ行う
    private void registerConditions(RegisterEvent event) {
        event.register(
                ForgeRegistries.Keys.RECIPE_SERIALIZERS,
                helper -> CraftingHelper.register(ConfigCondition.Serializer.INSTANCE));
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(AEItems.ARCANIUM_HELMET);
            event.accept(AEItems.ARCANIUM_CHESTPLATE);
            event.accept(AEItems.ARCANIUM_LEGGINGS);
            event.accept(AEItems.ARCANIUM_BOOTS);
            event.accept(AEItems.ARCANIUM_SWORD);
            event.accept(AEItems.ARCANIUM_AXE);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(AEItems.ARCANIUM_SHOVEL);
            event.accept(AEItems.ARCANIUM_PICKAXE);
            event.accept(AEItems.ARCANIUM_AXE);
            event.accept(AEItems.ARCANIUM_HOE);
        }
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(AEItems.FAMILIAR_SPAWN_EGG);
        }
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(AEBlocks.ENCHANTERS_WORKBENCH);
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(AEBlocks.ARCANIUM_BLOCK);
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModNetworking.register();
            AECriteriaTriggers.register();
            BrewingRecipeHandler.registerBrewingRecipes();
        });
    }
}
