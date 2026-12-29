package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.scratch221171.astralenchant.common.component.AEItemData;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;

public class OverMendingHandler {
    public static int repairPlayerItems(ServerPlayer player, int value) {
        var optional = getRandomItemWith(player, stack -> {
            // 耐久値の無いアイテムでは使い道が無いので、経験値を無駄にしない
            if (!stack.isDamageableItem()) return false;
            int level = AEUtil.getEnchantmentLevel(AEEnchantments.OVER_MENDING, stack);
            return level > 0 && AEItemData.getExtraDurability(stack) < maxExtra(level);
        });
        if (optional.isEmpty()) return value;

        var stack = optional.get();
        int level = AEUtil.getEnchantmentLevel(AEEnchantments.OVER_MENDING, stack);
        int i = (int) (value * getRepairRatio(stack));
        int currentExtra = AEItemData.getExtraDurability(stack);
        int j = Math.min(i, maxExtra(level) - currentExtra);
        AEItemData.setExtraDurability(stack, currentExtra + j);
        if (j > 0) {
            int k = value - j * value / i;
            if (k > 0) {
                return repairPlayerItems(player, k);
            }
        }
        return 0;
    }

    // 経験値1あたりの回復量。1.20.1の値は修繕がある前提(2倍)なので、1.21と同じく修繕が無ければ半分にする
    private static float getRepairRatio(ItemStack stack) {
        float ratio = stack.getXpRepairRatio();
        return stack.getEnchantmentLevel(Enchantments.MENDING) > 0 ? ratio : ratio / 2;
    }

    public static int consumeExtraDurability(ItemStack stack, int postUnbreakingDamage) {
        if (postUnbreakingDamage <= 0) return postUnbreakingDamage;
        int extra = AEItemData.getExtraDurability(stack);
        if (extra <= 0) return postUnbreakingDamage;

        int consumed = Math.min(extra, postUnbreakingDamage);
        AEItemData.setExtraDurability(stack, extra - consumed);
        return postUnbreakingDamage - consumed;
    }

    public static int maxExtra(int level) {
        return 100 * level * level;
    }

    private static Optional<ItemStack> getRandomItemWith(LivingEntity entity, Predicate<ItemStack> filter) {
        List<ItemStack> list = new ArrayList<>();
        for (EquipmentSlot equipmentslot : EquipmentSlot.values()) {
            ItemStack stack = entity.getItemBySlot(equipmentslot);
            if (filter.test(stack)) {
                list.add(stack);
            }
        }
        return Util.getRandomSafe(list, entity.getRandom());
    }
}
