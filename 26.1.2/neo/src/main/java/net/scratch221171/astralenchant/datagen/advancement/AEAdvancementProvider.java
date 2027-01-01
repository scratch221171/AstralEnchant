package net.scratch221171.astralenchant.datagen.advancement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.advancements.*;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import net.minecraft.advancements.criterion.EnchantmentPredicate;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.advancements.criterion.PlayerTrigger;
import net.minecraft.advancements.criterion.SummonedEntityTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.WithConditions;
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

    public AEAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        this(output, lookupProvider, new AEAdvancementGenerator());
    }

    private AEAdvancementProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            AEAdvancementGenerator generator) {
        super(output, lookupProvider, List.of(generator));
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

    private static final class AEAdvancementGenerator implements AdvancementSubProvider {
        private final List<ConditionalAdvancement> conditionals = new ArrayList<>();

        @Override
        public void generate(HolderLookup.@NonNull Provider registries, @NonNull Consumer<AdvancementHolder> saver) {
            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(
                            AEItems.ARCANE_QUARTZ,
                            Component.translatable("advancements.astralenchant.root.title"),
                            Component.translatable("advancements.astralenchant.root.description"),
                            Identifier.withDefaultNamespace("block/obsidian"),
                            AdvancementType.TASK,
                            false,
                            true,
                            false)
                    .addCriterion("requirement", InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.ARCANE_QUARTZ))
                    .save(saver, ModUtils.loc(ID.ROOT).toString());

            var enchantmentVessel = createChild(
                    root,
                    ID.ENCHANTMENT_VESSEL,
                    AEItems.ENCHANTMENT_VESSEL,
                    AdvancementType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.ENCHANTMENT_VESSEL),
                    saver);

            createChild(
                    enchantmentVessel,
                    ID.MYSTIC_REMNANTS,
                    AEItems.ALLAY_WING,
                    AdvancementType.TASK,
                    false,
                    false,
                    hasBook(registries, AEEnchantments.MYSTIC_REMNANTS),
                    withConditions(new ConfigCondition(ConfigID.MYSTIC_REMNANTS)));

            createChild(
                    enchantmentVessel,
                    ID.FEATHER_TOUCH,
                    Items.FEATHER,
                    AdvancementType.TASK,
                    false,
                    false,
                    hasBook(registries, AEEnchantments.FEATHER_TOUCH),
                    withConditions(new ConfigCondition(ConfigID.FEATHER_TOUCH)));

            createChild(
                    enchantmentVessel,
                    ID.FAMILIAR,
                    AEItems.FAMILIAR_SPAWN_EGG,
                    AdvancementType.TASK,
                    false,
                    false,
                    SummonedEntityTrigger.TriggerInstance.summonedEntity(EntityPredicate.Builder.entity()
                            .of(registries.lookupOrThrow(Registries.ENTITY_TYPE), AEEntityTypes.FAMILIAR.get())),
                    saver);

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
                    withConditions(new ConfigCondition(ConfigID.ALMIGHTY)));

            var buddingArcaniumIngot = createChild(
                    root,
                    ID.BUDDING_ARCANIUM_INGOT,
                    AEItems.BUDDING_ARCANIUM_INGOT,
                    AdvancementType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.BUDDING_ARCANIUM_INGOT),
                    saver);

            var resonantVessel = createChild(
                    buddingArcaniumIngot,
                    ID.RESONANT_VESSEL,
                    AEItems.RESONANT_VESSEL,
                    AdvancementType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.RESONANT_VESSEL),
                    saver);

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
                    withConditions(new ConfigCondition(ConfigID.LAST_STAND)));

            createChild(
                    resonantVessel,
                    ID.ESSENCE_OF_ENCHANTMENT,
                    Items.ENCHANTING_TABLE,
                    AdvancementType.TASK,
                    false,
                    false,
                    hasBook(registries, AEEnchantments.ESSENCE_OF_ENCHANTMENT),
                    withConditions(new ConfigCondition(ConfigID.ESSENCE_OF_ENCHANTMENT)));

            createChild(
                    resonantVessel,
                    ID.AFFINITY,
                    Items.ANVIL,
                    AdvancementType.TASK,
                    false,
                    false,
                    hasBook(registries, AEEnchantments.AFFINITY),
                    withConditions(new ConfigCondition(ConfigID.AFFINITY)));

            createChild(
                    resonantVessel,
                    ID.OVERLOAD,
                    Items.NETHER_STAR,
                    AdvancementType.CHALLENGE,
                    true,
                    false,
                    hasBook(registries, AEEnchantments.OVERLOAD),
                    withConditions(new ConfigCondition(ConfigID.OVERLOAD)));

            var luminite = createChild(
                    root,
                    ID.LUMINITE,
                    AEItems.LUMINITE,
                    AdvancementType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.LUMINITE),
                    saver);

            createChild(
                    luminite,
                    ID.ENCHANTERS_WORKBENCH,
                    AEBlocks.ENCHANTERS_WORKBENCH,
                    AdvancementType.GOAL,
                    true,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEBlocks.ENCHANTERS_WORKBENCH),
                    saver);
        }

        private Consumer<AdvancementHolder> withConditions(ICondition... conditions) {
            return advancement -> conditionals.add(new ConditionalAdvancement(advancement, List.of(conditions)));
        }
    }

    private static Criterion<?> hasBook(HolderLookup.Provider registries, ResourceKey<Enchantment> enchantment) {
        var predicates = List.of(new EnchantmentPredicate(
                registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment), MinMaxBounds.Ints.ANY));
        return InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item()
                .of(registries.lookupOrThrow(Registries.ITEM), Items.ENCHANTED_BOOK)
                .withComponents(DataComponentMatchers.Builder.components()
                        .partial(
                                DataComponentPredicates.STORED_ENCHANTMENTS,
                                EnchantmentsPredicate.storedEnchantments(predicates))
                        .build()));
    }

    private static AdvancementHolder createChild(
            AdvancementHolder parent,
            String id,
            ItemLike icon,
            AdvancementType type,
            boolean showToast,
            boolean hidden,
            Criterion<?> criterion,
            Consumer<AdvancementHolder> saver) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(
                        icon,
                        Component.translatable("advancements." + Constants.MODID + "." + id + ".title"),
                        Component.translatable("advancements." + Constants.MODID + "." + id + ".description"),
                        null,
                        type,
                        showToast,
                        true,
                        hidden)
                .addCriterion("requirement", criterion)
                .save(saver, ModUtils.loc(id).toString());
    }
}
