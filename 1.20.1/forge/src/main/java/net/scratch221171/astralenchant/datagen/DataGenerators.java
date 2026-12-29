package net.scratch221171.astralenchant.datagen;

import java.util.List;
import java.util.Set;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.datagen.advancement.AEAdvancementProvider;
import net.scratch221171.astralenchant.datagen.block.AEBlockLootTableProvider;
import net.scratch221171.astralenchant.datagen.block.AEBlockStateProvider;
import net.scratch221171.astralenchant.datagen.entity.AEEntityLootTableProvider;
import net.scratch221171.astralenchant.datagen.glm.AELootModifierProvider;
import net.scratch221171.astralenchant.datagen.guide.EnchantersGuideBook;
import net.scratch221171.astralenchant.datagen.lang.AEEnglishLangProvider;
import net.scratch221171.astralenchant.datagen.lang.AEJapaneseLangProvider;
import net.scratch221171.astralenchant.datagen.model.AEItemModelProvider;
import net.scratch221171.astralenchant.datagen.recipe.AECrushingRecipeGen;
import net.scratch221171.astralenchant.datagen.recipe.AEMixingRecipeGen;
import net.scratch221171.astralenchant.datagen.recipe.AERecipeProvider;
import net.scratch221171.astralenchant.datagen.tag.AEBlockTagsProvider;
import net.scratch221171.astralenchant.datagen.tag.AEEntityTypeTagsProvider;
import net.scratch221171.astralenchant.datagen.tag.AEItemTagsProvider;

@Mod.EventBusSubscriber(modid = Constants.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        Constants.LOGGER.info("Loading DataGenerators");

        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var lookup = event.getLookupProvider();
        var fileHelper = event.getExistingFileHelper();
        boolean server = event.includeServer();
        boolean client = event.includeClient();

        // Server
        generator.addProvider(
                server,
                new LootTableProvider(
                        output,
                        Set.of(),
                        List.of(
                                new LootTableProvider.SubProviderEntry(
                                        AEBlockLootTableProvider::new, LootContextParamSets.BLOCK),
                                new LootTableProvider.SubProviderEntry(
                                        AEEntityLootTableProvider::new, LootContextParamSets.ENTITY))));
        generator.addProvider(server, new AELootModifierProvider(output));
        generator.addProvider(server, new AERecipeProvider(output));
        generator.addProvider(server, new AECrushingRecipeGen(output));
        generator.addProvider(server, new AEMixingRecipeGen(output));
        generator.addProvider(server, new AEAdvancementProvider(output, lookup, fileHelper));
        var blockTags = generator.addProvider(server, new AEBlockTagsProvider(output, lookup, fileHelper));
        generator.addProvider(server, new AEItemTagsProvider(output, lookup, blockTags.contentsGetter(), fileHelper));
        generator.addProvider(server, new AEEntityTypeTagsProvider(output, lookup, fileHelper));

        // Modonomicon
        var enUs = new AEEnglishLangProvider(output);
        var jaJp = new AEJapaneseLangProvider(output);
        generator.addProvider(server, new EnchantersGuideBook(output, enUs, jaJp));

        // Client
        generator.addProvider(client, new AEBlockStateProvider(output, fileHelper));
        generator.addProvider(client, new AEItemModelProvider(output, fileHelper));
        // ガイドの文章が追加された後に書き出す必要があるので、必ず最後にする
        generator.addProvider(client, enUs);
        generator.addProvider(client, jaJp);
    }
}
