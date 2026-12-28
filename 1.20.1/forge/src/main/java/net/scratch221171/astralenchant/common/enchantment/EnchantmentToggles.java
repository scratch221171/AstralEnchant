package net.scratch221171.astralenchant.common.enchantment;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.config.CommonConfig;

/**
 * 設定によるエンチャントの有効・無効。
 * 1.20.1ではエンチャントの登録を設定で取りやめることができないため、無効なものは登録したまま、
 * 効果と入手方法だけを無くす。
 */
public final class EnchantmentToggles {
    /** 共通設定は登録より後に読み込まれるので、それまでは既定値(有効)として扱う */
    private static volatile boolean configLoaded = false;

    private EnchantmentToggles() {}

    public static void onConfigLoading(ModConfigEvent.Loading event) {
        if (event.getConfig().getType() == ModConfig.Type.COMMON) configLoaded = true;
    }

    public static boolean isEnabled(ResourceKey<Enchantment> key) {
        // 拡張はCuriosのスロットを増やすエンチャントなので、Curiosが無ければ意味がない
        if (key.equals(AEEnchantments.EXPANSE) && !ModList.get().isLoaded("curios")) return false;
        if (!configLoaded) return true;
        var entry = CommonConfig.getConditionEntries().get(key.location().getPath());
        return entry == null || entry.getAsBoolean();
    }

    public static boolean isEnabled(Enchantment enchantment) {
        return !(enchantment instanceof AEEnchantment ae) || isEnabled(ae.key());
    }
}
