package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.ConfigIdList;
import net.scratch221171.astralenchant.config.ServerConfig;

public class OverloadHandler {

    private static final ThreadLocal<Boolean> IS_CALCULATING = ThreadLocal.withInitial(() -> false);
    private static final ConfigIdList<ResourceLocation> BLACKLIST =
            new ConfigIdList<>("blacklist for Overload", ServerConfig.EnchantmentSettings.Overload.BLACKLIST, id -> id);

    public static void modifyLevels(GetEnchantmentLevelEvent event) {
        if (IS_CALCULATING.get()) return;
        if (event.getEnchantments().keySet().isEmpty()) return;

        event.getHolder(AEEnchantments.OVERLOAD).ifPresent(overload -> {
            int bonus;
            // ApotheosisのEndersurgeGem等に対応するため、overload自身の取得においてもGetEnchantmentLevelEventを発火
            // StackOverFlow防止用のIS_CALCULATING
            IS_CALCULATING.set(true);
            try {
                bonus = event.getStack().getEnchantmentLevel(overload);
            } finally {
                IS_CALCULATING.set(false);
            }

            // Overloadが付いていなければ何も増えない(ほとんどのアイテムはここで終わる)
            if (bonus <= 0) return;

            var enchantments = event.getEnchantments();
            var blacklist = BLACKLIST.get();
            for (var entry : enchantments.keySet()) {
                if (entry.is(AEEnchantments.OVERLOAD) || isBlacklisted(entry, blacklist)) continue;
                enchantments.upgrade(entry, enchantments.getLevel(entry) + bonus);
            }
        });
    }

    private static boolean isBlacklisted(Holder<Enchantment> enchantment, List<ResourceLocation> blacklist) {
        for (var id : blacklist) {
            if (enchantment.is(id)) return true;
        }
        return false;
    }
}
