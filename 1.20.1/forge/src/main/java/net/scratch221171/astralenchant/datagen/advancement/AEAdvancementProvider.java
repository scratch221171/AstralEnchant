package net.scratch221171.astralenchant.datagen.advancement;

import com.google.gson.JsonArray;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.advancements.critereon.SummonedEntityTrigger;
import net.minecraft.core.HolderLookup;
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
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.condition.ConfigCondition;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AECriteriaTriggers;
import net.scratch221171.astralenchant.common.registry.AEEnchantmentRegistry;
import net.scratch221171.astralenchant.common.registry.AEEntityTypes;
import net.scratch221171.astralenchant.common.registry.AEItems;
import net.scratch221171.astralenchant.config.ConfigID;
import org.jetbrains.annotations.NotNull;

public class AEAdvancementProvider extends ForgeAdvancementProvider {
    private final PackOutput.PathProvider pathProvider;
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
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "advancements");
        this.generator = generator;
    }

    // 標準の書き出しは条件に対応していない
    @Override
    public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache) {
        return super.run(cache)
                .thenCompose(ignored -> CompletableFuture.allOf(generator.conditionals.stream()
                        .map(entry -> {
                            var json = entry.advancement().deconstruct().serializeToJson();
                            var array = new JsonArray();
                            entry.conditions().forEach(condition -> array.add(CraftingHelper.serialize(condition)));
                            json.add("conditions", array);
                            return DataProvider.saveStable(
                                    cache,
                                    json,
                                    pathProvider.json(entry.advancement().getId()));
                        })
                        .toArray(CompletableFuture[]::new)));
    }

    private record ConditionalAdvancement(Advancement advancement, List<ICondition> conditions) {}

    private static final class AEAdvancementGenerator implements ForgeAdvancementProvider.AdvancementGenerator {
        private final List<ConditionalAdvancement> conditionals = new ArrayList<>();

        @Override
        public void generate(
                HolderLookup.@NotNull Provider registries,
                @NotNull Consumer<Advancement> saver,
                @NotNull ExistingFileHelper existingFileHelper) {
            Advancement root = Advancement.Builder.advancement()
                    .display(
                            new ItemStack(AEItems.ARCANE_QUARTZ.get()),
                            Component.translatable("advancements.astralenchant.root.title"),
                            Component.translatable("advancements.astralenchant.root.description"),
                            new ResourceLocation("textures/block/obsidian.png"),
                            FrameType.TASK,
                            false,
                            true,
                            false)
                    .addCriterion(
                            "requirement", InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.ARCANE_QUARTZ.get()))
                    .save(saver, ModUtils.loc(ID.ROOT), existingFileHelper);

            var enchantmentVessel = createChild(
                    root,
                    ID.ENCHANTMENT_VESSEL,
                    AEItems.ENCHANTMENT_VESSEL.get(),
                    FrameType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.ENCHANTMENT_VESSEL.get()),
                    saver,
                    existingFileHelper);

            createChild(
                    enchantmentVessel,
                    ID.MYSTIC_REMNANTS,
                    AEItems.ALLAY_WING.get(),
                    FrameType.TASK,
                    false,
                    false,
                    hasBook(AEEnchantments.MYSTIC_REMNANTS),
                    withConditions(new ConfigCondition(ConfigID.MYSTIC_REMNANTS)),
                    existingFileHelper);

            createChild(
                    enchantmentVessel,
                    ID.FEATHER_TOUCH,
                    Items.FEATHER,
                    FrameType.TASK,
                    false,
                    false,
                    hasBook(AEEnchantments.FEATHER_TOUCH),
                    withConditions(new ConfigCondition(ConfigID.FEATHER_TOUCH)),
                    existingFileHelper);

            createChild(
                    enchantmentVessel,
                    ID.FAMILIAR,
                    AEItems.FAMILIAR_SPAWN_EGG.get(),
                    FrameType.TASK,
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
                    FrameType.GOAL,
                    true,
                    true,
                    new PlayerTrigger.TriggerInstance(
                            AECriteriaTriggers.BREAK_UNBREAKABLE.getId(), ContextAwarePredicate.ANY),
                    withConditions(new ConfigCondition(ConfigID.ALMIGHTY)),
                    existingFileHelper);

            var buddingArcaniumIngot = createChild(
                    root,
                    ID.BUDDING_ARCANIUM_INGOT,
                    AEItems.BUDDING_ARCANIUM_INGOT.get(),
                    FrameType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.BUDDING_ARCANIUM_INGOT.get()),
                    saver,
                    existingFileHelper);

            var resonantVessel = createChild(
                    buddingArcaniumIngot,
                    ID.RESONANT_VESSEL,
                    AEItems.RESONANT_VESSEL.get(),
                    FrameType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.RESONANT_VESSEL.get()),
                    saver,
                    existingFileHelper);

            createChild(
                    resonantVessel,
                    ID.LAST_STAND,
                    Items.TOTEM_OF_UNDYING,
                    FrameType.GOAL,
                    true,
                    false,
                    new PlayerTrigger.TriggerInstance(AECriteriaTriggers.LAST_STAND.getId(), ContextAwarePredicate.ANY),
                    withConditions(new ConfigCondition(ConfigID.LAST_STAND)),
                    existingFileHelper);

            createChild(
                    resonantVessel,
                    ID.ESSENCE_OF_ENCHANTMENT,
                    Items.ENCHANTING_TABLE,
                    FrameType.TASK,
                    false,
                    false,
                    hasBook(AEEnchantments.ESSENCE_OF_ENCHANTMENT),
                    withConditions(new ConfigCondition(ConfigID.ESSENCE_OF_ENCHANTMENT)),
                    existingFileHelper);

            createChild(
                    resonantVessel,
                    ID.AFFINITY,
                    Items.ANVIL,
                    FrameType.TASK,
                    false,
                    false,
                    hasBook(AEEnchantments.AFFINITY),
                    withConditions(new ConfigCondition(ConfigID.AFFINITY)),
                    existingFileHelper);

            createChild(
                    resonantVessel,
                    ID.OVERLOAD,
                    Items.NETHER_STAR,
                    FrameType.CHALLENGE,
                    true,
                    false,
                    hasBook(AEEnchantments.OVERLOAD),
                    withConditions(new ConfigCondition(ConfigID.OVERLOAD)),
                    existingFileHelper);

            var luminite = createChild(
                    root,
                    ID.LUMINITE,
                    AEItems.LUMINITE.get(),
                    FrameType.TASK,
                    false,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEItems.LUMINITE.get()),
                    saver,
                    existingFileHelper);

            createChild(
                    luminite,
                    ID.ENCHANTERS_WORKBENCH,
                    AEBlocks.ENCHANTERS_WORKBENCH.get(),
                    FrameType.GOAL,
                    true,
                    false,
                    InventoryChangeTrigger.TriggerInstance.hasItems(AEBlocks.ENCHANTERS_WORKBENCH.get()),
                    saver,
                    existingFileHelper);
        }

        private Consumer<Advancement> withConditions(ICondition... conditions) {
            return advancement -> conditionals.add(new ConditionalAdvancement(advancement, List.of(conditions)));
        }
    }

    private static InventoryChangeTrigger.TriggerInstance hasBook(ResourceKey<Enchantment> enchantment) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item()
                .of(Items.ENCHANTED_BOOK)
                .hasStoredEnchantment(
                        new EnchantmentPredicate(AEEnchantmentRegistry.get(enchantment), MinMaxBounds.Ints.ANY))
                .build());
    }

    private static Advancement createChild(
            Advancement parent,
            String id,
            ItemLike icon,
            FrameType type,
            boolean showToast,
            boolean hidden,
            CriterionTriggerInstance criterion,
            Consumer<Advancement> saver,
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
