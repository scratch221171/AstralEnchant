package net.scratch221171.astralenchant.common.registry;

import java.util.Comparator;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.component.AEItemData;
import net.scratch221171.astralenchant.common.enchantment.EnchantmentToggles;
import net.scratch221171.astralenchant.common.init.AEEnchantments;

public class AECreativeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTER =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MODID);

    public static final RegistryObject<CreativeModeTab>
            MAIN =
                    REGISTER.register("astralenchant_main", () -> CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.astralenchant.main"))
                            .icon(() -> new ItemStack(AEItems.ARCANE_QUARTZ.get()))
                            .displayItems((parameters, output) -> AEItems.REGISTER
                                    .getEntries()
                                    .forEach(e -> {
                                        if (e.getId().equals(AEItems.BUDDING_ARCANIUM_INGOT.getId())) {
                                            for (float progress = 0.0f; progress < 1.0f; progress += 0.25f) {
                                                ItemStack stack = new ItemStack(e.get());
                                                AEItemData.setProcessingProgress(stack, progress);
                                                output.accept(stack);
                                            }
                                        } else {
                                            output.accept(e.get());
                                        }
                                    }))
                            .build()),
            ENCHANTMENT =
                    REGISTER.register("astralenchant_enchantment", () -> CreativeModeTab.builder()
                            .title(Component.translatable("itemGroup.astralenchant.enchantment"))
                            .icon(() -> new ItemStack(AEItems.ENCHANTMENT_VESSEL.get()))
                            .displayItems((parameters, output) -> AEEnchantments.getAll().stream()
                                    .filter(EnchantmentToggles::isEnabled)
                                    .sorted(Comparator.comparing(
                                            key -> key.location().getPath()))
                                    .map(AEEnchantmentRegistry::get)
                                    .forEach(enchantment -> output.accept(EnchantedBookItem.createForEnchantment(
                                            new EnchantmentInstance(enchantment, enchantment.getMaxLevel())))))
                            .build());

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
