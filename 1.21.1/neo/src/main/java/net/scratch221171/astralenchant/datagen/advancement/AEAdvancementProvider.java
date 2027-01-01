package net.scratch221171.astralenchant.datagen.advancement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemEnchantmentsPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicates;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.advancements.critereon.SummonedEntityTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.WithConditions;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.condition.ConfigCondition;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AECriteriaTriggers;
import net.scratch221171.astralenchant.common.registry.AEEntityTypes;
import net.scratch221171.astralenchant.common.registry.AEItems;
import net.scratch221171.astralenchant.config.ConfigID;
import org.jspecify.annotations.NonNull;

public class AEAdvancementProvider extends AdvancementProvider {
    private final PackOutput.PathProvider pathProvider;
    private final CompletableFuture<HolderLookup.Provider> lookupProvider;
    private final AEAdvancementGenerator generator;

    public AEAdvancementProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper) {
        this(output, lookupProvider, existingFileHelper, new AEAdvancementGenerator());
    }

    private AEAdvancementProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper,
            AEAdvancementGenerator generator) {
        super(output, lookupProvider, existingFileHelper, List.of(generator));
        this.pathProvider = output.createRegistryElementsPathProvider(Registries.ADVANCEMENT);
        this.lookupProvider = lookupProvider;
        this.generator = generator;
    }

    // 標準の書き出しは条件に対応していない
    @Override
    public @NonNull CompletableFuture<?> run(@NonNull CachedOutput cache) {
        return super.run(cache)
                .thenCompose(ignored ->
                        lookupProvider.thenCompose(registries -> CompletableFuture.allOf(generator.conditionals.stream()
                                .map(entry -> DataProvider.saveStable(
                                        cache,
                                        registries,
                                        Advancement.CONDITIONAL_CODEC,
                                        Optional.of(new WithConditions<>(
                                                entry.conditions(),
                                                entry.advancement().value())),
                                        pathProvider.json(entry.advancement().id())))
                                .toArray(CompletableFuture[]::new))));
    }

    private record ConditionalAdvancement(AdvancementHolder advancement, List<ICondition> conditions) {}

    private static final class AEAdvancementGenerator implements AdvancementProvider.AdvancementGenerator {
        private final List<ConditionalAdvancement> conditionals = new ArrayList<>();

        @Override
        public void generate(
                HolderLookup.@NonNull Provider registries,
                @NonNull Consumer<AdvancementHolder> saver,
                @NonNull ExistingFileHelper existingFileHelper) {
            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(
                            new ItemStack(AEItems.ARCANE_QUARTZ.get()),
                            Component.translatable("advancements.astralenchant.root.title"),
                            Component.translatable("advancements.astralenchant.root.description"),
                            ResourceLocation.withDefaultNamespace("textures/block/obsidian.png"),
                            AdvancementType.TASK,
                            false,
                            true,
                            false)
                    .addCriterion("requirement", InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.ARCANE_QUARTZ))
                    .save(saver, ModUtils.loc(ID.ROOT), existingFileHelper);

            var enchantmentVessel = createChild(
                    root,
                    ID.ENCHANTMENT_VESSEL,
                    AEItems.ENCHANTMENT_VESSEL,
                    AdvancementType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.ENCHANTMENT_VESSEL),
                    saver,
                    existingFileHelper);

            createChild(
                    enchantmentVessel,
                    ID.MYSTIC_REMNANTS,
                    AEItems.ALLAY_WING,
                    AdvancementType.TASK,
                    false,
                    false,
                    hasBook(registries, AEEnchantments.MYSTIC_REMNANTS),
                    withConditions(new ConfigCondition(ConfigID.MYSTIC_REMNANTS)),
                    existingFileHelper);

            createChild(
                    enchantmentVessel,
                    ID.FEATHER_TOUCH,
                    Items.FEATHER,
                    AdvancementType.TASK,
                    false,
                    false,
                    hasBook(registries, AEEnchantments.FEATHER_TOUCH),
                    withConditions(new ConfigCondition(ConfigID.FEATHER_TOUCH)),
                    existingFileHelper);

            createChild(
                    enchantmentVessel,
                    ID.FAMILIAR,
                    AEItems.FAMILIAR_SPAWN_EGG,
                    AdvancementType.TASK,
                    false,
                    false,
                    SummonedEntityTrigger.TriggerInstance.summonedEntity(
                            EntityPredicate.Builder.entity().of(AEEntityTypes.FAMILIAR.get())),
                    saver,
                    existingFileHelper);

            createChild(
                    enchantmentVessel,
                    ID.BREAK_UNBREAKABLE,
                    Items.BEDROCK,
                    AdvancementType.GOAL,
                    true,
                    true,
                    AECriteriaTriggers.BREAK_UNBREAKABLE
                            .get()
                            .createCriterion(new PlayerTrigger.TriggerInstance(Optional.empty())),
                    withConditions(new ConfigCondition(ConfigID.ALMIGHTY)),
                    existingFileHelper);

            var buddingArcaniumIngot = createChild(
                    root,
                    ID.BUDDING_ARCANIUM_INGOT,
                    AEItems.BUDDING_ARCANIUM_INGOT,
                    AdvancementType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.BUDDING_ARCANIUM_INGOT),
                    saver,
                    existingFileHelper);

            var resonantVessel = createChild(
                    buddingArcaniumIngot,
                    ID.RESONANT_VESSEL,
                    AEItems.RESONANT_VESSEL,
                    AdvancementType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.RESONANT_VESSEL),
                    saver,
                    existingFileHelper);

            createChild(
                    resonantVessel,
                    ID.LAST_STAND,
                    Items.TOTEM_OF_UNDYING,
                    AdvancementType.GOAL,
                    true,
                    false,
                    AECriteriaTriggers.LAST_STAND
                            .get()
                            .createCriterion(new PlayerTrigger.TriggerInstance(Optional.empty())),
                    withConditions(new ConfigCondition(ConfigID.LAST_STAND)),
                    existingFileHelper);

            createChild(
                    resonantVessel,
                    ID.ESSENCE_OF_ENCHANTMENT,
                    Items.ENCHANTING_TABLE,
                    AdvancementType.TASK,
                    false,
                    false,
                    hasBook(registries, AEEnchantments.ESSENCE_OF_ENCHANTMENT),
                    withConditions(new ConfigCondition(ConfigID.ESSENCE_OF_ENCHANTMENT)),
                    existingFileHelper);

            createChild(
                    resonantVessel,
                    ID.AFFINITY,
                    Items.ANVIL,
                    AdvancementType.TASK,
                    false,
                    false,
                    hasBook(registries, AEEnchantments.AFFINITY),
                    withConditions(new ConfigCondition(ConfigID.AFFINITY)),
                    existingFileHelper);

            createChild(
                    resonantVessel,
                    ID.OVERLOAD,
                    Items.NETHER_STAR,
                    AdvancementType.CHALLENGE,
                    true,
                    false,
                    hasBook(registries, AEEnchantments.OVERLOAD),
                    withConditions(new ConfigCondition(ConfigID.OVERLOAD)),
                    existingFileHelper);

            var luminite = createChild(
                    root,
                    ID.LUMINITE,
                    AEItems.LUMINITE,
                    AdvancementType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.LUMINITE),
                    saver,
                    existingFileHelper);

            createChild(
                    luminite,
                    ID.ENCHANTERS_WORKBENCH,
                    AEBlocks.ENCHANTERS_WORKBENCH,
                    AdvancementType.GOAL,
                    true,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEBlocks.ENCHANTERS_WORKBENCH),
                    saver,
                    existingFileHelper);
        }

        private Consumer<AdvancementHolder> withConditions(ICondition... conditions) {
            return advancement -> conditionals.add(new ConditionalAdvancement(advancement, List.of(conditions)));
        }
    }

    private static Criterion<?> hasBook(HolderLookup.Provider registries, ResourceKey<Enchantment> enchantment) {
        var predicates = List.of(new EnchantmentPredicate(
                registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment), MinMaxBounds.Ints.ANY));
        return InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item()
                .of(Items.ENCHANTED_BOOK)
                .withSubPredicate(
                        ItemSubPredicates.STORED_ENCHANTMENTS,
                        ItemEnchantmentsPredicate.storedEnchantments(predicates)));
    }

    private static AdvancementHolder createChild(
            AdvancementHolder parent,
            String id,
            ItemLike icon,
            AdvancementType type,
            boolean showToast,
            boolean hidden,
            Criterion<?> criterion,
            Consumer<AdvancementHolder> saver,
            ExistingFileHelper existingFileHelper) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(
                        new ItemStack(icon),
                        Component.translatable("advancements." + Constants.MODID + "." + id + ".title"),
                        Component.translatable("advancements." + Constants.MODID + "." + id + ".description"),
                        null,
                        type,
                        showToast,
                        true,
                        hidden)
                .addCriterion("requirement", criterion)
                .save(saver, ModUtils.loc(id), existingFileHelper);
    }
}
