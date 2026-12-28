package net.scratch221171.astralenchant.datagen.advancement;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.FrameType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.ForgeAdvancementProvider;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AEItems;
import org.jetbrains.annotations.NotNull;

public class AEAdvancementProvider extends ForgeAdvancementProvider {
    public AEAdvancementProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, existingFileHelper, List.of(new AEAdvancementGenerator()));
    }

    private static final class AEAdvancementGenerator implements ForgeAdvancementProvider.AdvancementGenerator {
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

            createChild(
                    root,
                    ID.ENCHANTMENT_VESSEL,
                    AEItems.ENCHANTMENT_VESSEL.get(),
                    FrameType.TASK,
                    false,
                    saver,
                    existingFileHelper);
            var budding = createChild(
                    root,
                    ID.BUDDING_ARCANIUM_INGOT,
                    AEItems.BUDDING_ARCANIUM_INGOT.get(),
                    FrameType.TASK,
                    false,
                    saver,
                    existingFileHelper);
            createChild(
                    budding,
                    ID.RESONANT_VESSEL,
                    AEItems.RESONANT_VESSEL.get(),
                    FrameType.TASK,
                    false,
                    saver,
                    existingFileHelper);
            createChild(
                    root,
                    ID.ENCHANTERS_WORKBENCH,
                    AEBlocks.ENCHANTERS_WORKBENCH.get(),
                    FrameType.GOAL,
                    true,
                    saver,
                    existingFileHelper);
        }
    }

    /** itemを手に入れると達成する進捗。itemはアイコンにもなる */
    private static Advancement createChild(
            Advancement parent,
            String id,
            ItemLike item,
            FrameType type,
            boolean showToast,
            Consumer<Advancement> saver,
            ExistingFileHelper existingFileHelper) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(
                        new ItemStack(item),
                        Component.translatable("advancements." + Constants.MODID + "." + id + ".title"),
                        Component.translatable("advancements." + Constants.MODID + "." + id + ".description"),
                        null,
                        type,
                        showToast,
                        true,
                        false)
                .addCriterion("requirement", InventoryChangeTrigger.TriggerInstance.hasItems(item))
                .save(saver, ModUtils.loc(id), existingFileHelper);
    }
}
