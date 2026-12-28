package net.scratch221171.astralenchant.compat.curios.handler;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import net.scratch221171.astralenchant.mixin.compat.curios.CurioAttributeModifiersMixin;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotAttribute;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;
import top.theillusivec4.curios.api.type.ISlotType;

public final class CuriosExpanseHandler {

    private static final Identifier MODIFIER_ID = ModUtils.loc(ID.EXPANSE);

    /**
     * イベントからは装備中のスロットが分からないため、装備できるすべての種類のスロットについて
     * 「そのスロットに着けたときだけ、そのスロットを増やす」効果を付ける。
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

    /** 増やした分のスロットに着けたものでさらに増えるのを防ぐ。{@link CurioAttributeModifiersMixin}から呼ばれる */
    public static boolean isAllowed(SlotContext slotContext, AttributeModifier modifier) {
        if (!modifier.id().equals(MODIFIER_ID)) return true;
        if (!ServerConfig.EnchantmentSettings.Expanse.BASE_SLOTS_ONLY.getAsBoolean()) return true;

        var entity = slotContext.entity();
        if (entity == null) return false;
        int baseSize = CuriosApi.getSlot(slotContext.identifier(), entity.level())
                .map(ISlotType::getSize)
                .orElse(0);
        return slotContext.index() < baseSize;
    }
}
