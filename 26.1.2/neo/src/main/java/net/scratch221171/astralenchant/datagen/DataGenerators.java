package net.scratch221171.astralenchant.datagen;

import com.klikli_dev.modonomicon.api.datagen.LanguageProviderCache;
import com.klikli_dev.modonomicon.api.datagen.NeoBookProvider;
import com.klikli_dev.modonomicon.api.datagen.research.ResearchCache;
import java.util.List;
import java.util.Set;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.datagen.advancement.AEAdvancementProvider;
import net.scratch221171.astralenchant.datagen.block.AEBlockLootTableProvider;
import net.scratch221171.astralenchant.datagen.bootstrap.AEEnchantmentBootstrap;
import net.scratch221171.astralenchant.datagen.entity.AEEntityLootTableProvider;
import net.scratch221171.astralenchant.datagen.glm.AELootModifierProvider;
import net.scratch221171.astralenchant.datagen.guide.EnchantersGuideBook;
import net.scratch221171.astralenchant.datagen.lang.AEEnglishLangProvider;
import net.scratch221171.astralenchant.datagen.lang.AEJapaneseLangProvider;
import net.scratch221171.astralenchant.datagen.model.AEEquipmentAssetProvider;
import net.scratch221171.astralenchant.datagen.model.AEModelProvider;
import net.scratch221171.astralenchant.datagen.recipe.AECompatRecipeProvider;
import net.scratch221171.astralenchant.datagen.recipe.AERecipeProvider;
import net.scratch221171.astralenchant.datagen.tag.AEBlockTagsProvider;
import net.scratch221171.astralenchant.datagen.tag.AEEnchantmentTagsProvider;
import net.scratch221171.astralenchant.datagen.tag.AEEntityTypeTagsProvider;
import net.scratch221171.astralenchant.datagen.tag.AEItemTagsProvider;

@EventBusSubscriber(modid = Constants.MODID)
public final class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        Constants.LOGGER.info("Loading DataGenerators");
        var generator = event.getGenerator();

        // Server
        event.createDatapackRegistryObjects(
                new RegistrySetBuilder().add(Registries.ENCHANTMENT, AEEnchantmentBootstrap::bootstrap),
                AEEnchantmentBootstrap::applyConditions);

        event.createProvider((output, future) -> new LootTableProvider(
                output,
                Set.of(),
                List.of(
                        new LootTableProvider.SubProviderEntry(
                                AEBlockLootTableProvider::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(
                                AEEntityLootTableProvider::new, LootContextParamSets.ENTITY)),
                future));
        event.createProvider(AELootModifierProvider::new);

        event.createProvider(AERecipeProvider.Runner::new);
        event.createProvider(AECompatRecipeProvider::new);

        event.createProvider(AEAdvancementProvider::new);

        event.createProvider(AEEnchantmentTagsProvider::new);
        event.createProvider(AEEntityTypeTagsProvider::new);
        event.createBlockAndItemTags(AEBlockTagsProvider::new, AEItemTagsProvider::new);

        // Modonomicon
        var enUsCache = new AEEnglishLangProvider(generator.getPackOutput());
        var jaJpCache = new AEJapaneseLangProvider(generator.getPackOutput());

        event.addProvider(NeoBookProvider.of(
                event,
                new LanguageProviderCache("en_us"),
                new ResearchCache(),
                new EnchantersGuideBook(enUsCache, jaJpCache)));

        // Client
        event.createProvider(AEModelProvider::new);
        event.createProvider(AEEquipmentAssetProvider::new);

        event.addProvider(enUsCache);
        event.addProvider(jaJpCache);
    }
}
