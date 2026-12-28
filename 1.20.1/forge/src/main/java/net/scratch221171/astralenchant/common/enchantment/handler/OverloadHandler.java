package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;
import net.scratch221171.astralenchant.common.enchantment.EnchantmentToggles;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AEEnchantmentRegistry;
import net.scratch221171.astralenchant.common.util.ConfigIdList;
import net.scratch221171.astralenchant.config.ServerConfig;

public class OverloadHandler {
    private static final String OVERLOAD_ID = AEEnchantments.OVERLOAD.location().toString();
    private static final ConfigIdList<ResourceLocation> BLACKLIST =
            new ConfigIdList<>("blacklist for Overload", ServerConfig.EnchantmentSettings.Overload.BLACKLIST, id -> id);

    /** 過負荷による増加と、設定による無効化を反映したレベルを返す */
    public static int modifyLevel(ItemStack stack, Enchantment enchantment, int level) {
        // 付いていないエンチャントは増えない(ほとんどのアイテムはここで終わる)
        if (level <= 0) return level;
        if (!EnchantmentToggles.isEnabled(enchantment)) return 0;
        var overload = AEEnchantmentRegistry.get(AEEnchantments.OVERLOAD);
        // 過負荷自身のレベルを調べるときはここで終わるので、無限に再帰することはない
        if (overload == null || enchantment == overload) return level;
        if (!hasOverloadTag(stack)) return level;
        int bonus = stack.getEnchantmentLevel(overload);
        return bonus <= 0 || isBlacklisted(enchantment) ? level : level + bonus;
    }

    // レベルの取得は全エンチャントのIDを解析するので重い。付いているかどうかだけを文字列の比較で先に調べる
    private static boolean hasOverloadTag(ItemStack stack) {
        var enchantments = stack.getEnchantmentTags();
        for (int i = 0; i < enchantments.size(); i++) {
            if (OVERLOAD_ID.equals(enchantments.getCompound(i).getString("id"))) return true;
        }
        return false;
    }

    /** {@link #modifyLevel}を、アイテムに付いているすべてのエンチャントに対して行う */
    public static Map<Enchantment, Integer> modifyLevels(ItemStack stack, Map<Enchantment, Integer> levels) {
        if (levels.isEmpty()) return levels;
        Map<Enchantment, Integer> result = new LinkedHashMap<>();
        levels.forEach((enchantment, level) -> {
            int modified = modifyLevel(stack, enchantment, level);
            if (modified > 0) result.put(enchantment, modified);
        });
        return result;
    }

    private static boolean isBlacklisted(Enchantment enchantment) {
        var blacklist = BLACKLIST.get();
        return !blacklist.isEmpty() && blacklist.contains(ForgeRegistries.ENCHANTMENTS.getKey(enchantment));
    }
}
