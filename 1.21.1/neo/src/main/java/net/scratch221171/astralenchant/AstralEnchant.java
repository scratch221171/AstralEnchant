package net.scratch221171.astralenchant;

import java.util.Comparator;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.scratch221171.astralenchant.common.condition.ConfigCondition;
import net.scratch221171.astralenchant.common.condition.WrenchCondition;
import net.scratch221171.astralenchant.common.enchantment.WrenchAvailability;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.*;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.compat.clumps.ClumpsCompat;
import net.scratch221171.astralenchant.compat.curios.CuriosCompat;
import net.scratch221171.astralenchant.compat.gregtech.GregTechCompat;
import net.scratch221171.astralenchant.compat.immersiveengineering.ImmersiveEngineeringCompat;
import net.scratch221171.astralenchant.compat.justdirethings.JustDireThingsCompat;
import net.scratch221171.astralenchant.compat.oritech.OritechCompat;
import net.scratch221171.astralenchant.compat.powah.PowahCompat;
import net.scratch221171.astralenchant.config.ModConfigs;
import net.scratch221171.astralenchant.mdk.config.PlatformConfigRegistrar;
import net.scratch221171.astralenchant.mdk.config.VersionedConfigSpec;

@Mod(Constants.MODID)
public class AstralEnchant {
    public AstralEnchant(IEventBus modEventBus, ModContainer modContainer) {
        Constants.LOGGER.debug(Constants.INITIALIZING, ModUtils.loc("1.21.1-neo"));
        PlatformConfigRegistrar.registerAll(modContainer, VersionedConfigSpec.bindAll(ModConfigs.ALL));

        modEventBus.addListener(this::registerMisc);
        modEventBus.addListener(this::registerCreativeTabs);
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.addListener(WrenchAvailability::onTagsUpdated);

        AEItems.register(modEventBus);
        AEArmorMaterials.register(modEventBus);
        AEBlocks.register(modEventBus);
        AEDataComponents.register(modEventBus);
        AEMenuTypes.register(modEventBus);
        AEAttributes.register(modEventBus);
        AEEntityTypes.register(modEventBus);
        AERecipeSerializers.register(modEventBus);
        AECriteriaTriggers.register(modEventBus);

        if (ModList.get().isLoaded("curios")) {
            CuriosCompat.registerCuriosEvents();
        }

        if (ModList.get().isLoaded("clumps")) {
            ClumpsCompat.registerClumpsEvents();
        }
        if (ModList.get().isLoaded("justdirethings")) {
            JustDireThingsCompat.registerJustDireThingsEvents();
        }
        if (ModList.get().isLoaded("oritech")) {
            OritechCompat.registerOritechEvents();
        }
        if (ModList.get().isLoaded("gtceu")) {
            GregTechCompat.registerGregTechEvents();
        }
        if (ModList.get().isLoaded("immersiveengineering")) {
            ImmersiveEngineeringCompat.registerImmersiveEngineeringEvents();
        }
        if (ModList.get().isLoaded("powah")) {
            PowahCompat.registerPowahEvents();
        }

        NeoForgeMod.enableMergedAttributeTooltips();
    }

    private void registerMisc(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.CONDITION_CODECS, helper -> {
            helper.register(ModUtils.loc("config_condition"), ConfigCondition.CODEC);
            helper.register(ModUtils.loc("wrench_exists"), WrenchCondition.CODEC);
        });
    }

    private void registerCreativeTabs(RegisterEvent event) {
        event.register(Registries.CREATIVE_MODE_TAB, helper -> {
            helper.register(
                    ModUtils.loc("astralenchant_main"),
                    CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.astralenchant.main"))
                            .icon(() -> new ItemStack(AEItems.ARCANE_QUARTZ.get()))
                            .displayItems((parameters, output) -> {
                                AEItems.REGISTER.getEntries().forEach(e -> {
                                    if (e == AEItems.BUDDING_ARCANIUM_INGOT) {
                                        for (float progress = 0.0f; progress < 1.0f; progress += 0.25f) {
                                            ItemStack stack = new ItemStack(AEItems.BUDDING_ARCANIUM_INGOT.get());
                                            stack.set(AEDataComponents.PROCESSING_PROGRESS, progress);
                                            output.accept(stack);
                                        }
                                    } else {
                                        output.accept(e.get());
                                    }
                                });
                            })
                            .build());
            helper.register(
                    ModUtils.loc("astralenchant_enchantment"),
                    CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.astralenchant.enchantment"))
                            .icon(() -> new ItemStack(AEItems.ENCHANTMENT_VESSEL.get()))
                            .displayItems((parameters, output) -> AEEnchantments.getAll().stream()
                                    .sorted(Comparator.comparing(
                                            key -> key.location().getPath()))
                                    .forEach(key -> AEUtil.getEnchantmentHolder(key)
                                            .ifPresent(h -> output.accept(EnchantedBookItem.createForEnchantment(
                                                    new EnchantmentInstance(
                                                            h.getDelegate(),
                                                            h.value().getMaxLevel()))))))
                            .build());
        });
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

    private void commonSetup(FMLCommonSetupEvent event) {}
}
