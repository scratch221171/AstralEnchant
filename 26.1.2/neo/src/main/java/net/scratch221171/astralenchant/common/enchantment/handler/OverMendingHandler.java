package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEDataComponents;
import net.scratch221171.astralenchant.common.util.AEUtil;
import org.jspecify.annotations.Nullable;

public class OverMendingHandler {

    @Nullable private static Player pickingUp;

    public static void startPickup(PlayerXpEvent.PickupXp event) {
        pickingUp = event.getEntity();
    }

    public static void endPickup() {
        pickingUp = null;
    }

    /** オーブを拾うイベントの中で修繕まで済ませて、残りの経験値を直接渡すmodがある */
    public static int repairDuringPickup(Player player, int value) {
        if (value <= 0 || player != pickingUp || !(player instanceof ServerPlayer serverPlayer)) return value;
        return repairPlayerItems(serverPlayer, value);
    }

    public static int repairPlayerItems(ServerPlayer player, int value) {
        var optional = getRandomItemWith(player, stack -> {
            if (!stack.isDamageableItem()) return false;
            int level = AEUtil.getEnchantmentLevel(AEEnchantments.OVER_MENDING, stack);
            return level > 0 && stack.getOrDefault(AEDataComponents.EXTRA_DURABILITY, 0) < maxExtra(level);
        });
        if (optional.isPresent()) {
            var stack = optional.get();
            int level = AEUtil.getEnchantmentLevel(AEEnchantments.OVER_MENDING, stack);
            int i = EnchantmentHelper.modifyDurabilityToRepairFromXp(
                    (ServerLevel) player.level(), stack, (int) (value * stack.getXpRepairRatio()));
            int currentExtra = stack.getOrDefault(AEDataComponents.EXTRA_DURABILITY, 0);
            int j = Math.min(i, maxExtra(level) - currentExtra);
            stack.set(AEDataComponents.EXTRA_DURABILITY, currentExtra + j);
            if (j > 0) {
                int k = value - (int) ((long) j * value / i); // まとまった大量の経験値では、intだと桁があふれる
                if (k > 0) {
                    return repairPlayerItems(player, k);
                }
            }

            return 0;
        } else {
            return value;
        }
    }

    public static int consumeExtraDurability(ItemStack stack, int postUnbreakingDamage) {
        if (postUnbreakingDamage <= 0) return postUnbreakingDamage;

        int extra = stack.getOrDefault(AEDataComponents.EXTRA_DURABILITY, 0);
        if (extra <= 0) return postUnbreakingDamage;

        int consumed = Math.min(extra, postUnbreakingDamage);
        int remaining = extra - consumed;
        if (remaining > 0) {
            stack.set(AEDataComponents.EXTRA_DURABILITY, remaining);
        } else {
            stack.remove(AEDataComponents.EXTRA_DURABILITY);
        }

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
