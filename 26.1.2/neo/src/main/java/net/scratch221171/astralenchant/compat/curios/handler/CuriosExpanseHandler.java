package net.scratch221171.astralenchant.compat.curios.handler;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.CuriosResources;
import top.theillusivec4.curios.api.SlotAttribute;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import top.theillusivec4.curios.api.event.SlotModifiersUpdatedEvent;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/**
 * 装備ごとにスロットを増やす効果を付けると、着けた場所や着け外しの順番によって数が変わってしまう。
 * そのため、スロットの種類ごとに1つだけ効果を付け、今着けているものから数え直す
 */
public final class CuriosExpanseHandler {
    private static final Identifier MODIFIER_ID = ModUtils.loc(ID.EXPANSE);

    /** ワールドを読み込んでから最初のtickが終わるまで、Curiosが保存時のスロットの数を保つために付けている効果 */
    private static final Identifier SIZE_SHIFT = CuriosResources.resource("size_shift");

    private static final Set<LivingEntity> CHANGED = Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * ツールチップのための表示。実際の効果は{@link #recount}で付ける。
     * イベントからは装備中のスロットが分からないため、装備できるすべての種類のスロットについて付ける
     */
    public static void addModifier(CurioAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        int level = AEUtil.getEnchantmentLevel(AEEnchantments.EXPANSE, stack);
        if (level <= 0) return;

        var modifier = new AttributeModifier(MODIFIER_ID, level, AttributeModifier.Operation.ADD_VALUE);
        for (String slot : CuriosApi.getItemStackSlots(
                        stack, EffectiveSide.get().isClient())
                .keySet()) {
            event.addModifier(SlotAttribute.getOrCreate(slot), modifier, slot);
        }
    }

    public static boolean isDisplayOnly(AttributeModifier modifier) {
        return modifier.id().equals(MODIFIER_ID);
    }

    public static void onCurioChange(CurioChangeEvent event) {
        LivingEntity entity = event.getEntity();
        markChanged(entity);
        if (entity.level().isClientSide()) return;

        // 読み込んだ直後は、tickが終わる前に増やしておかないと、増えた分のスロットにあったものが外れてしまう。
        // 他の装備の効果がまだ付いていないので多めに数えることになるが、次のonTickPreで正しい数になる
        CuriosApi.getCuriosInventory(entity)
                .filter(inventory -> inventory.getCurios().values().stream()
                        .anyMatch(handler -> handler.getModifiers().containsKey(SIZE_SHIFT)))
                .ifPresent(CuriosExpanseHandler::recount);
    }

    public static void onSlotsUpdate(SlotModifiersUpdatedEvent event) {
        markChanged(event.getEntity());
    }

    // 死んだときなど、増加分だけが新しい体に引き継がれることがある
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) markChanged(player);
    }

    private static void markChanged(LivingEntity entity) {
        if (!entity.level().isClientSide()) CHANGED.add(entity);
    }

    // スロットの数がクライアントに送られる前に画面が開き直されるとずれてしまうため、装備のtickより前に済ませる
    public static void onTickPre(ServerTickEvent.Pre event) {
        if (CHANGED.isEmpty()) return;
        var entities = List.copyOf(CHANGED);
        CHANGED.clear();
        for (LivingEntity entity : entities) {
            if (!entity.isRemoved()) {
                CuriosApi.getCuriosInventory(entity).ifPresent(CuriosExpanseHandler::recount);
            }
        }
    }

    private static void recount(ICuriosItemHandler inventory) {
        for (var handler : inventory.getCurios().values()) {
            // スロットが減って外れた装備の分だけ、さらに減ることがある
            boolean changed;
            do {
                changed = updateBonus(handler);
            } while (changed);
        }
    }

    private static boolean updateBonus(ICurioStacksHandler handler) {
        var levels = getLevels(handler);
        int bonus = ServerConfig.EnchantmentSettings.Expanse.STACKABLE.getAsBoolean()
                ? levels.sum()
                : levels.max().orElse(0);

        var current = handler.getModifiers().get(MODIFIER_ID);
        if (bonus == (current == null ? 0 : (int) current.amount())) return false;
        handler.removeModifier(MODIFIER_ID);
        if (bonus > 0) {
            handler.addTransientModifier(
                    new AttributeModifier(MODIFIER_ID, bonus, AttributeModifier.Operation.ADD_VALUE));
        }
        return true;
    }

    private static IntStream getLevels(ICurioStacksHandler handler) {
        var stacks = handler.getStacks();
        var activeStates = handler.getActiveStates();
        var levels = IntStream.builder();
        for (int i = 0; i < stacks.getSlots(); i++) {
            if (i < activeStates.size() && !activeStates.get(i)) continue;
            int level = AEUtil.getEnchantmentLevel(AEEnchantments.EXPANSE, stacks.getStackInSlot(i));
            if (level > 0) levels.add(level);
        }
        return levels.build();
    }
}
