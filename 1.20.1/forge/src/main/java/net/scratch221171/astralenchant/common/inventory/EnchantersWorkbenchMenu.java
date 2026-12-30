package net.scratch221171.astralenchant.common.inventory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.scratch221171.astralenchant.common.component.AEItemData;
import net.scratch221171.astralenchant.common.component.DisabledEnchantments;
import net.scratch221171.astralenchant.common.enchantment.EnchantmentToggles;
import net.scratch221171.astralenchant.common.enchantment.handler.CurseOfEnchantmentHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEBlocks;
import net.scratch221171.astralenchant.common.registry.AEMenuTypes;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.jetbrains.annotations.NotNull;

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
                    (ResourceKey<Enchantment> key) -> key.location().getPath())
            .thenComparing(ResourceKey::location);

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

        this.addSlot(new FuelSlot());
        this.addSlot(new Slot(inputSlots, INPUT_SLOT, INPUT_X, ROW_Y));
        this.addSlot(new OutputSlot());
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
    public void slotsChanged(@NotNull Container container) {
        super.slotsChanged(container);
        if (updatingResult) return;
        if (!this.serverSide) return;

        ItemStack input = this.inputSlots.getItem(INPUT_SLOT);
        if (!ItemStack.isSameItemSameTags(input, lastInputSnapshot)) {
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

            this.resultSlots.setItem(OUTPUT_SLOT, applyToggles(input, pendingToggles));
            this.cost.set(pendingToggles.size() * FUEL_PER_TOGGLE);
        } finally {
            updatingResult = false;
        }
    }

    /** 本に付いているだけの呪いは効果を持たないので、別に調べる */
    public static boolean isLocked(ItemStack stack) {
        return CurseOfEnchantmentHandler.isCursed(stack)
                || AEUtil.getStoredEnchantmentLevel(AEEnchantments.CURSE_OF_ENCHANTMENT, stack) > 0;
    }

    public static ItemStack applyToggles(ItemStack input, Set<ResourceKey<Enchantment>> toggles) {
        ItemStack preview = input.copy();
        Map<Enchantment, Integer> current = EnchantmentHelper.getEnchantments(preview);
        DisabledEnchantments disabled = AEItemData.getDisabledEnchantments(preview);

        // 競合はresolveConflicts()で解消済み。ここで途中経過に対して調べると、処理する順番で結果が変わってしまう
        for (ResourceKey<Enchantment> key : toggles) {
            var enchantment = ForgeRegistries.ENCHANTMENTS.getValue(key.location());
            if (enchantment == null || enchantment.isCurse()) continue;

            int currentLevel = current.getOrDefault(enchantment, 0);
            if (currentLevel > 0) {
                current.remove(enchantment);
                disabled = disabled.with(key, currentLevel);
            } else {
                var entry = disabled.get(key);
                if (entry.isPresent()) {
                    current.put(enchantment, entry.get().level());
                    disabled = disabled.without(key);
                }
            }
        }

        // 本の場合、setEnchantmentsは今あるものに足すだけ
        if (preview.is(Items.ENCHANTED_BOOK)) preview.removeTagKey(EnchantedBookItem.TAG_STORED_ENCHANTMENTS);
        EnchantmentHelper.setEnchantments(current, preview);
        AEItemData.setDisabledEnchantments(preview, disabled);
        return preview;
    }

    public void handleToggleRequest(ResourceKey<Enchantment> key) {
        if (!this.serverSide) return;

        ItemStack input = this.inputSlots.getItem(INPUT_SLOT);
        if (input.isEmpty()) return;

        var enchantment = ForgeRegistries.ENCHANTMENTS.getValue(key.location());
        if (enchantment == null || enchantment.isCurse()) return;
        // 親和のトグルが保留中でも正しく動くように、適用した結果から調べる
        boolean present = getEnchantmentList(applyToggles(input, pendingToggles)).stream()
                .anyMatch(e -> e.id().equals(key) && !e.blockedByConflict());
        if (!present) return;

        if (!pendingToggles.remove(key)) {
            pendingToggles.add(key);
        }

        // 負けた側のトグルも確定させておかないと、後の無関係な操作で復活してしまう
        resolveConflicts(input);

        updateResult();
    }

    private void resolveConflicts(ItemStack input) {
        Map<Enchantment, Integer> original = EnchantmentHelper.getEnchantments(input);
        var affinity = ForgeRegistries.ENCHANTMENTS.getValue(AEEnchantments.AFFINITY.location());

        boolean affinityDesired = EnchantmentToggles.isEnabled(AEEnchantments.AFFINITY)
                && original.containsKey(affinity) ^ pendingToggles.contains(AEEnchantments.AFFINITY);
        if (affinityDesired) return;

        List<Enchantment> candidates = new ArrayList<>();
        for (Enchantment enchantment : original.keySet()) {
            if (enchantment == affinity || enchantment.isCurse()) continue;
            if (!pendingToggles.contains(AEUtil.keyOf(enchantment))) {
                candidates.add(enchantment);
            }
        }
        // 付けた順番に左右されず、残る側が毎回同じになるようにする
        candidates.sort(Comparator.comparing(AEUtil::keyOf, LIST_ORDER));
        for (ResourceKey<Enchantment> key : pendingToggles) {
            var enchantment = ForgeRegistries.ENCHANTMENTS.getValue(key.location());
            if (enchantment == null || enchantment == affinity || enchantment.isCurse()) continue;
            if (original.containsKey(enchantment)) continue;
            candidates.add(enchantment);
        }

        Set<Enchantment> kept = new HashSet<>();
        for (Enchantment enchantment : candidates) {
            if (EnchantmentHelper.isEnchantmentCompatible(kept, enchantment)) {
                kept.add(enchantment);
            } else if (original.containsKey(enchantment)) {
                pendingToggles.add(AEUtil.keyOf(enchantment));
            } else {
                pendingToggles.remove(AEUtil.keyOf(enchantment));
            }
        }
    }

    private void onOutputTaken(Player player) {
        ItemStack input = this.inputSlots.getItem(INPUT_SLOT);
        if (input.isEmpty()) return;

        int cost = getCost();
        ItemStack fuel = this.inputSlots.getItem(FUEL_SLOT);
        if (!player.getAbilities().instabuild) {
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

    public static List<DisplayEntry> getEnchantmentList(ItemStack stack) {
        List<DisplayEntry> result = new ArrayList<>();
        if (stack.isEmpty()) return result;

        Map<Enchantment, Integer> current = EnchantmentHelper.getEnchantments(stack);
        boolean affinityActive = EnchantmentToggles.isEnabled(AEEnchantments.AFFINITY)
                && current.containsKey(ForgeRegistries.ENCHANTMENTS.getValue(AEEnchantments.AFFINITY.location()));

        current.forEach((enchantment, level) ->
                result.add(new DisplayEntry(AEUtil.keyOf(enchantment), level, true, enchantment.isCurse(), false)));
        for (var e : AEItemData.getDisabledEnchantments(stack).entries()) {
            var enchantment = ForgeRegistries.ENCHANTMENTS.getValue(e.id().location());
            if (enchantment == null) continue;
            boolean curse = enchantment.isCurse();
            boolean blocked = !curse && !affinityActive && !isCompatibleWithCurrent(enchantment, current);
            result.add(new DisplayEntry(e.id(), e.level(), false, curse, blocked));
        }

        result.sort(Comparator.comparing(DisplayEntry::id, LIST_ORDER));
        return result;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(this.access, player, AEBlocks.ENCHANTERS_WORKBENCH.get());
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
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
    public void removed(@NotNull Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.inputSlots));
    }

    private boolean canTakeOutput(Player player) {
        if (this.cost.get() <= 0) return false;
        if (player.getAbilities().instabuild) return true;
        if (this.inputSlots.getItem(INPUT_SLOT).isEmpty()) return false;
        return this.inputSlots.getItem(FUEL_SLOT).getCount() >= this.cost.get();
    }

    private static boolean isCompatibleWithCurrent(Enchantment enchantment, Map<Enchantment, Integer> current) {
        return current.containsKey(enchantment)
                || EnchantmentHelper.isEnchantmentCompatible(current.keySet(), enchantment);
    }

    public record DisplayEntry(
            ResourceKey<Enchantment> id, int level, boolean enabled, boolean curse, boolean blockedByConflict) {}

    // 1.20.1のSlotは、CIで使われる配布版のクラスでは引数の名前がすべて同じになっている。
    // 匿名クラスにするとその名前が引き継がれてコンパイルできないので、名前付きのクラスにしている

    private class FuelSlot extends Slot {
        private FuelSlot() {
            super(inputSlots, FUEL_SLOT, FUEL_X, ROW_Y);
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return stack.is(AETags.Items.GEMS_LUMINITE);
        }
    }

    private class OutputSlot extends Slot {
        private OutputSlot() {
            super(resultSlots, OUTPUT_SLOT, OUTPUT_X, ROW_Y);
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(@NotNull Player player) {
            return EnchantersWorkbenchMenu.this.canTakeOutput(player);
        }

        @Override
        public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
            EnchantersWorkbenchMenu.this.onOutputTaken(player);
            super.onTake(player, stack);
        }
    }
}
