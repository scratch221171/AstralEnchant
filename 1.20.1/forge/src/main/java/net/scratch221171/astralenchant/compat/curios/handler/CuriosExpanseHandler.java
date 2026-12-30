package net.scratch221171.astralenchant.compat.curios.handler;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotAttribute;
import top.theillusivec4.curios.api.SlotContext;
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
    private static final UUID MODIFIER_ID = UUID.fromString("8c4a870a-7afb-4e11-9b4c-9c05a67e1bec");
    private static final String MODIFIER_NAME = ModUtils.loc(ID.EXPANSE).toString();

    private static final Set<LivingEntity> CHANGED = Collections.newSetFromMap(new IdentityHashMap<>());

    /** ツールチップのための表示。サーバーでは、実際の効果は{@link #recount}で付ける */
    public static void addModifier(CurioAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        int level = AEUtil.getEnchantmentLevel(AEEnchantments.EXPANSE, stack);
        if (level <= 0) return;

        SlotContext slotContext = event.getSlotContext();
        LivingEntity entity = slotContext.entity();
        boolean isServer = entity != null && !entity.level().isClientSide;
        if (isServer && !isRestoring(entity, slotContext.identifier())) return;

        event.addModifier(
                SlotAttribute.getOrCreate(slotContext.identifier()),
                createModifier(isServer ? MODIFIER_ID : event.getUuid(), level));
    }

    private static AttributeModifier createModifier(UUID id, int amount) {
        return new AttributeModifier(id, MODIFIER_NAME, amount, AttributeModifier.Operation.ADDITION);
    }

    /**
     * ワールドを読み込んだ直後、Curiosは保存されていたスロットの増加分を、今の装備が付けるものと照らし合わせて整理する。
     * そのときだけは、こちらの効果も装備が付けているように見せる
     */
    private static boolean isRestoring(LivingEntity entity, String identifier) {
        return CuriosApi.getCuriosInventory(entity)
                .resolve()
                .flatMap(inventory -> inventory.getStacksHandler(identifier))
                .map(handler -> !handler.getCachedModifiers().isEmpty())
                .orElse(false);
    }

    public static void onCurioChange(CurioChangeEvent event) {
        markChanged(event.getEntity());
    }

    public static void onSlotsUpdate(SlotModifiersUpdatedEvent event) {
        markChanged(event.getEntity());
    }

    // 死んだときなど、増加分だけが新しい体に引き継がれることがある
    public static void onJoinLevel(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) markChanged(player);
    }

    private static void markChanged(LivingEntity entity) {
        if (!entity.level().isClientSide) CHANGED.add(entity);
    }

    // スロットの数がクライアントに送られる前に画面が開き直されるとずれてしまうため、装備のtickより前に済ませる
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || CHANGED.isEmpty()) return;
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
        if (bonus == (current == null ? 0 : (int) current.getAmount())) return false;
        handler.removeModifier(MODIFIER_ID);
        if (bonus > 0) {
            handler.addTransientModifier(createModifier(MODIFIER_ID, bonus));
        }
        return true;
    }

    private static IntStream getLevels(ICurioStacksHandler handler) {
        var stacks = handler.getStacks();
        var levels = IntStream.builder();
        for (int i = 0; i < stacks.getSlots(); i++) {
            int level = AEUtil.getEnchantmentLevel(AEEnchantments.EXPANSE, stacks.getStackInSlot(i));
            if (level > 0) levels.add(level);
        }
        return levels.build();
    }
}
