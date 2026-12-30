package net.scratch221171.astralenchant.common.inventory;

import java.util.*;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.scratch221171.astralenchant.common.component.DisabledEnchantments;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AEDataComponents;
import net.scratch221171.astralenchant.common.registry.AEMenuTypes;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.jspecify.annotations.NonNull;

public class EnchantersWorkbenchMenu extends AbstractContainerMenu {

    public static final int FUEL_SLOT = 0;
    public static final int INPUT_SLOT = 1;
    public static final int OUTPUT_SLOT = 2;

    private static final int INV_SLOT_START = 3;
    private static final int USE_ROW_SLOT_END = 39;

    private static final int FUEL_X = 136;
    private static final int INPUT_X = 162;
    private static final int OUTPUT_X = 220;
    private static final int ROW_Y = 37;

    private static final int FUEL_PER_TOGGLE = 1;

    private static final Comparator<ResourceKey<Enchantment>> LIST_ORDER = Comparator.comparing(
                    (ResourceKey<Enchantment> key) -> key.identifier().getPath())
            .thenComparing(ResourceKey::identifier);

    private final ContainerLevelAccess access;
    private final boolean serverSide;
    private final DataSlot cost = DataSlot.standalone();

    public int getCost() {
        return this.cost.get();
    }

    private final Container resultSlots = new ResultContainer();
    private final Container inputSlots = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            EnchantersWorkbenchMenu.this.slotsChanged(this);
        }
    };

    private final Set<ResourceKey<Enchantment>> pendingToggles = new LinkedHashSet<>();

    private ItemStack lastInputSnapshot = ItemStack.EMPTY;

    /** 出力スロットへの書き込みが、自分自身のリスナーを再び呼んでしまうのを防ぐ */
    private boolean updatingResult = false;

    public EnchantersWorkbenchMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public EnchantersWorkbenchMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(AEMenuTypes.ENCHANTERS_WORKBENCH.get(), containerId);
        this.access = access;
        this.serverSide = access != ContainerLevelAccess.NULL;

        this.addSlot(new Slot(inputSlots, FUEL_SLOT, FUEL_X, ROW_Y) {
            @Override
            public boolean mayPlace(@NonNull ItemStack stack) {
                return stack.is(AETags.Items.GEMS_LUMINITE);
            }
        });
        this.addSlot(new Slot(inputSlots, INPUT_SLOT, INPUT_X, ROW_Y));
        this.addSlot(new Slot(resultSlots, OUTPUT_SLOT, OUTPUT_X, ROW_Y) {
            @Override
            public boolean mayPlace(@NonNull ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(@NonNull Player player) {
                return EnchantersWorkbenchMenu.this.canTakeOutput(player);
            }

            @Override
            public void onTake(@NonNull Player player, @NonNull ItemStack stack) {
                EnchantersWorkbenchMenu.this.onOutputTaken(player);
                super.onTake(player, stack);
            }
        });
        this.addDataSlot(cost);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 108 + j * 18, 84 + i * 18));
            }
        }
        for (int k = 0; k < 9; k++) {
            this.addSlot(new Slot(playerInventory, k, 108 + k * 18, 142));
        }
    }

    @Override
    public void slotsChanged(@NonNull Container container) {
        super.slotsChanged(container);
        if (updatingResult) return;
        if (!this.serverSide) return;

        ItemStack input = this.inputSlots.getItem(INPUT_SLOT);
        if (!ItemStack.isSameItemSameComponents(input, lastInputSnapshot)) {
            pendingToggles.clear();
            lastInputSnapshot = input.copy();
        }
        updateResult();
    }

    private void updateResult() {
        ItemStack input = this.inputSlots.getItem(INPUT_SLOT);

        updatingResult = true;
        try {
            if (input.isEmpty() || pendingToggles.isEmpty() || isLocked(input)) {
                this.resultSlots.setItem(OUTPUT_SLOT, ItemStack.EMPTY);
                return;
            }

            HolderLookup.Provider provider = resolveRegistries();
            if (provider == null) {
                this.resultSlots.setItem(OUTPUT_SLOT, input.copy());
                return;
            }

            this.resultSlots.setItem(OUTPUT_SLOT, applyToggles(input, pendingToggles, provider));
            this.cost.set(pendingToggles.size() * FUEL_PER_TOGGLE);
        } finally {
            updatingResult = false;
        }
    }

    /** 本に付いているだけの呪いは効果を持たないので、別に調べる */
    public static boolean isLocked(ItemStack stack) {
        ItemEnchantments stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);
        return AEUtil.getEnchantmentLevel(AEEnchantments.CURSE_OF_ENCHANTMENT, stack) > 0
                || AEUtil.getEnchantmentLevel(AEEnchantments.CURSE_OF_ENCHANTMENT, stored) > 0;
    }

    public static ItemStack applyToggles(
            ItemStack input, Set<ResourceKey<Enchantment>> toggles, HolderLookup.Provider provider) {
        ItemStack preview = input.copy();
        var type = preview.is(Items.ENCHANTED_BOOK) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;

        ItemEnchantments current = preview.getOrDefault(type, ItemEnchantments.EMPTY);
        DisabledEnchantments disabled =
                preview.getOrDefault(AEDataComponents.DISABLED_ENCHANTMENTS.get(), DisabledEnchantments.EMPTY);

        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(current);
        var lookup = provider.lookupOrThrow(Registries.ENCHANTMENT);

        // 競合はresolveConflicts()で解消済み。ここで途中経過に対して調べると、処理する順番で結果が変わってしまう
        for (ResourceKey<Enchantment> key : toggles) {
            var holderOpt = lookup.get(key);
            if (holderOpt.isEmpty()) continue;
            var holder = holderOpt.get();
            if (holder.is(EnchantmentTags.CURSE)) continue;

            int currentLevel = mutable.getLevel(holder);
            if (currentLevel > 0) {
                mutable.set(holder, 0);
                disabled = disabled.with(key, currentLevel);
            } else {
                var entry = disabled.get(key);
                if (entry.isPresent()) {
                    mutable.set(holder, entry.get().level());
                    disabled = disabled.without(key);
                }
            }
        }

        preview.set(type, mutable.toImmutable());
        if (disabled.isEmpty()) {
            preview.remove(AEDataComponents.DISABLED_ENCHANTMENTS.get());
        } else {
            preview.set(AEDataComponents.DISABLED_ENCHANTMENTS.get(), disabled);
        }
        return preview;
    }

    public void handleToggleRequest(ResourceKey<Enchantment> key) {
        if (!this.serverSide) return;

        ItemStack input = this.inputSlots.getItem(INPUT_SLOT);
        if (input.isEmpty()) return;

        HolderLookup.Provider provider = resolveRegistries();
        if (provider == null) return;

        var holderOpt = provider.lookupOrThrow(Registries.ENCHANTMENT).get(key);
        if (holderOpt.isEmpty() || holderOpt.get().is(EnchantmentTags.CURSE)) return;

        // 親和のトグルが保留中でも正しく動くように、適用した結果から調べる
        boolean present = getEnchantmentList(applyToggles(input, pendingToggles, provider), provider).stream()
                .anyMatch(e -> e.id().equals(key) && !e.blockedByConflict());
        if (!present) return;

        if (!pendingToggles.remove(key)) {
            pendingToggles.add(key);
        }

        // 負けた側のトグルも確定させておかないと、後の無関係な操作で復活してしまう
        resolveConflicts(input, provider);

        updateResult();
    }

    private void resolveConflicts(ItemStack input, HolderLookup.Provider provider) {
        var type = input.is(Items.ENCHANTED_BOOK) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
        ItemEnchantments original = input.getOrDefault(type, ItemEnchantments.EMPTY);
        var lookup = provider.lookupOrThrow(Registries.ENCHANTMENT);

        boolean affinityOriginallyEnabled = AEUtil.getEnchantmentLevel(AEEnchantments.AFFINITY, original) > 0;
        boolean affinityDesired = affinityOriginallyEnabled ^ pendingToggles.contains(AEEnchantments.AFFINITY);
        if (affinityDesired) return;

        List<ResourceKey<Enchantment>> candidates = new ArrayList<>();

        for (var holder : original.keySet()) {
            holder.unwrapKey().ifPresent(key -> {
                if (key.equals(AEEnchantments.AFFINITY)) return;
                if (holder.is(EnchantmentTags.CURSE)) return;
                if (!pendingToggles.contains(key)) {
                    candidates.add(key);
                }
            });
        }
        // アイテム内での並びは起動するたびに変わり得るので、残る側が毎回同じになるようにする
        candidates.sort(LIST_ORDER);
        for (ResourceKey<Enchantment> key : pendingToggles) {
            if (key.equals(AEEnchantments.AFFINITY)) continue;
            if (AEUtil.getEnchantmentLevel(key, original) > 0) continue;
            var holderOpt = lookup.get(key);
            if (holderOpt.isEmpty() || holderOpt.get().is(EnchantmentTags.CURSE)) continue;
            candidates.add(key);
        }

        Set<Holder<Enchantment>> keptHolders = new HashSet<>();
        List<ResourceKey<Enchantment>> forcedOff = new ArrayList<>();
        for (ResourceKey<Enchantment> key : candidates) {
            var holderOpt = lookup.get(key);
            if (holderOpt.isEmpty()) continue;
            var holder = holderOpt.get();
            if (EnchantmentHelper.isEnchantmentCompatible(keptHolders, holder)) {
                keptHolders.add(holder);
            } else {
                forcedOff.add(key);
            }
        }

        for (ResourceKey<Enchantment> key : forcedOff) {
            if (AEUtil.getEnchantmentLevel(key, original) > 0) {
                pendingToggles.add(key);
            } else {
                pendingToggles.remove(key);
            }
        }
    }

    private void onOutputTaken(Player player) {
        ItemStack input = this.inputSlots.getItem(INPUT_SLOT);
        if (input.isEmpty()) return;

        int cost = getCost();
        ItemStack fuel = this.inputSlots.getItem(FUEL_SLOT);
        if (!player.hasInfiniteMaterials()) {
            if (fuel.getCount() < cost) {
                return;
            }
            fuel.shrink(cost);
        }

        this.access.execute((level, pos) ->
                level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F));

        this.inputSlots.setItem(INPUT_SLOT, ItemStack.EMPTY);
        this.pendingToggles.clear();
        this.lastInputSnapshot = ItemStack.EMPTY;
    }

    public static List<DisplayEntry> getEnchantmentList(ItemStack stack, HolderLookup.Provider provider) {
        List<DisplayEntry> result = new ArrayList<>();
        if (stack.isEmpty()) return result;

        var type = stack.is(Items.ENCHANTED_BOOK) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
        ItemEnchantments current = stack.getOrDefault(type, ItemEnchantments.EMPTY);
        DisabledEnchantments disabled =
                stack.getOrDefault(AEDataComponents.DISABLED_ENCHANTMENTS.get(), DisabledEnchantments.EMPTY);
        var lookup = provider.lookupOrThrow(Registries.ENCHANTMENT);

        boolean affinityActive = lookup.get(AEEnchantments.AFFINITY)
                .map(h -> current.getLevel(h) > 0)
                .orElse(false);

        for (var entry : current.entrySet()) {
            var holder = entry.getKey();
            boolean curse = holder.is(EnchantmentTags.CURSE);
            holder.unwrapKey()
                    .ifPresent(key -> result.add(new DisplayEntry(key, entry.getIntValue(), true, curse, false)));
        }
        for (var e : disabled.entries()) {
            lookup.get(e.id()).ifPresent(holder -> {
                boolean curse = holder.is(EnchantmentTags.CURSE);
                boolean blocked = !curse && !affinityActive && !isCompatibleWithCurrent(holder, current);
                result.add(new DisplayEntry(e.id(), e.level(), false, curse, blocked));
            });
        }
        result.sort(Comparator.comparing(DisplayEntry::id, LIST_ORDER));
        return result;
    }

    private HolderLookup.Provider resolveRegistries() {
        final HolderLookup.Provider[] holder = new HolderLookup.Provider[1];
        this.access.execute((level, pos) -> holder[0] = level.registryAccess());
        return holder[0];
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return stillValid(this.access, player, AEBlocks.ENCHANTERS_WORKBENCH.get());
    }

    @Override
    public @NonNull ItemStack quickMoveStack(@NonNull Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            result = stackInSlot.copy();

            if (index == OUTPUT_SLOT) {
                if (!canTakeOutput(player)) {
                    return ItemStack.EMPTY;
                }
                if (!this.moveItemStackTo(stackInSlot, INV_SLOT_START, USE_ROW_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stackInSlot, result);
                // 一部しか入らなかった分は、下のonOutputTakenで出力が消える前に落とす
                if (!stackInSlot.isEmpty()) player.drop(stackInSlot.copyAndClear(), false);
                this.onOutputTaken(player);
            } else if (index == INPUT_SLOT || index == FUEL_SLOT) {
                if (!this.moveItemStackTo(stackInSlot, INV_SLOT_START, USE_ROW_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (stackInSlot.is(AETags.Items.GEMS_LUMINITE)) {
                if (!this.moveItemStackTo(stackInSlot, FUEL_SLOT, FUEL_SLOT + 1, false)
                        && !this.moveItemStackTo(stackInSlot, INPUT_SLOT, INPUT_SLOT + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stackInSlot, INPUT_SLOT, INPUT_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }

            if (stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public void removed(@NonNull Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.inputSlots));
    }

    private boolean canTakeOutput(Player player) {
        if (this.cost.get() <= 0) return false;
        if (player.hasInfiniteMaterials()) return true;
        if (this.inputSlots.getItem(INPUT_SLOT).isEmpty()) return false;
        return this.inputSlots.getItem(FUEL_SLOT).getCount() >= this.cost.get();
    }

    private static boolean isCompatibleWithCurrent(Holder<Enchantment> holder, ItemEnchantments current) {
        for (var entry : current.entrySet()) {
            Holder<Enchantment> existing = entry.getKey();
            if (existing.equals(holder)) continue;
            if (!EnchantmentHelper.isEnchantmentCompatible(current.keySet(), holder)) return false;
        }
        return true;
    }

    public record DisplayEntry(
            ResourceKey<Enchantment> id, int level, boolean enabled, boolean curse, boolean blockedByConflict) {}
}
