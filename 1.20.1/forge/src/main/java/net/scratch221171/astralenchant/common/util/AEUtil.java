package net.scratch221171.astralenchant.common.util;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.scratch221171.astralenchant.common.enchantment.AEEnchantment;
import net.scratch221171.astralenchant.common.enchantment.EnchantmentToggles;
import net.scratch221171.astralenchant.common.registry.AEEnchantmentRegistry;

public class AEUtil {
    /** エンチャントの実体。登録が終わる前や、設定で無効なときは空 */
    public static Optional<Enchantment> getEnchantment(ResourceKey<Enchantment> key) {
        return Optional.ofNullable(AEEnchantmentRegistry.get(key)).filter(EnchantmentToggles::isEnabled);
    }

    /** 装備しているもののうち、最も高いレベル */
    public static int getEnchantmentLevel(ResourceKey<Enchantment> key, LivingEntity entity) {
        int max = 0;
        if (AEEnchantmentRegistry.get(key) instanceof AEEnchantment enchantment) {
            for (EquipmentSlot slot : enchantment.activeSlots()) {
                max = Math.max(max, getEnchantmentLevel(enchantment, entity.getItemBySlot(slot)));
            }
        }
        return max;
    }

    /**
     * {@link #getEnchantmentLevel(ResourceKey, LivingEntity)} が1以上かどうかを調べる。
     * 毎tickや攻撃のたびに呼ぶ処理のため、効果のあるスロットだけを見て、見つかり次第終わる。
     */
    public static boolean isEquippedWith(ResourceKey<Enchantment> key, LivingEntity entity) {
        if (!(AEEnchantmentRegistry.get(key) instanceof AEEnchantment enchantment)) return false;
        for (EquipmentSlot slot : enchantment.activeSlots()) {
            if (getEnchantmentLevel(enchantment, entity.getItemBySlot(slot)) > 0) return true;
        }
        return false;
    }

    // Overloadなどによる増減も含めたエンチャントレベルを取得する(増減と設定による無効化はItemStackMixinで行う)
    public static int getEnchantmentLevel(ResourceKey<Enchantment> key, ItemStack stack) {
        var enchantment = AEEnchantmentRegistry.get(key);
        return enchantment == null ? 0 : getEnchantmentLevel(enchantment, stack);
    }

    private static int getEnchantmentLevel(Enchantment enchantment, ItemStack stack) {
        return stack.isEmpty() || !stack.hasTag() ? 0 : stack.getEnchantmentLevel(enchantment);
    }

    /** エンチャントの本に入っているエンチャントのレベル。本以外では常に0 */
    public static int getStoredEnchantmentLevel(ResourceKey<Enchantment> key, ItemStack stack) {
        if (!stack.is(Items.ENCHANTED_BOOK)) return 0;
        return getEnchantment(key)
                .map(enchantment -> EnchantmentHelper.getEnchantments(stack).getOrDefault(enchantment, 0))
                .orElse(0);
    }

    public static ResourceKey<Enchantment> keyOf(Enchantment enchantment) {
        return enchantment instanceof AEEnchantment ae
                ? ae.key()
                : ForgeRegistries.ENCHANTMENTS.getResourceKey(enchantment).orElse(null);
    }

    /** 名前から決まる、属性修飾子のID。同じ名前なら常に同じIDになる */
    public static UUID modifierId(String name) {
        return UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
    }

    public static void modifyTooltip(
            List<Component> tooltip, Predicate<Component> filter, Function<Component, Component> function) {
        for (int i = 0; i < tooltip.size(); i++) {
            var entry = tooltip.get(i);
            if (!filter.test(entry)) continue;
            tooltip.set(i, function.apply(entry));
        }
    }

    public static boolean isTranslationOf(Component c, String key) {
        return c.getContents() instanceof TranslatableContents t && t.getKey().equals(key);
    }
}
