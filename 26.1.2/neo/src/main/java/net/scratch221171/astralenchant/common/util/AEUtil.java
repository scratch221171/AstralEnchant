package net.scratch221171.astralenchant.common.util;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class AEUtil {
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = EquipmentSlot.values();

    private static Optional<RegistryAccess> getRegistryAccess() {
        var server = ServerLifecycleHooks.getCurrentServer();
        // シングルプレイのサーバースレッドではクライアントのlevelがまだnullのことがある(ワールド参加直後など)ので、
        // サーバー側の処理では必ずサーバーのレジストリを使う
        if (FMLEnvironment.getDist().isDedicatedServer() || (server != null && server.isSameThread())) {
            return Optional.ofNullable(server).map(MinecraftServer::registryAccess);
        }
        return Optional.ofNullable(Minecraft.getInstance().level).map(Level::registryAccess);
    }

    public static Optional<Holder.Reference<Enchantment>> getEnchantmentHolder(ResourceKey<Enchantment> key) {
        return getRegistryAccess().flatMap(access -> getEnchantmentHolder(key, access));
    }

    public static Optional<Holder.Reference<Enchantment>> getEnchantmentHolder(
            ResourceKey<Enchantment> key, Entity entity) {
        return getEnchantmentHolder(key, entity.level());
    }

    public static Optional<Holder.Reference<Enchantment>> getEnchantmentHolder(
            ResourceKey<Enchantment> key, Level level) {
        return getEnchantmentHolder(key, level.registryAccess());
    }

    public static Optional<Holder.Reference<Enchantment>> getEnchantmentHolder(
            ResourceKey<Enchantment> key, HolderLookup.Provider provider) {
        return provider.holder(key);
    }

    public static int getEnchantmentLevel(ResourceKey<Enchantment> key, LivingEntity entity) {
        return getEnchantmentHolder(key, entity.level())
                .map(holder -> EnchantmentHelper.getEnchantmentLevel(holder, entity))
                .orElse(0);
    }

    /**
     * {@link EnchantmentHelper#getEnchantmentLevel(Holder, LivingEntity)} が1以上かどうかを調べる。
     * 毎tickや攻撃のたびに呼ぶ処理のため、何も装備していないエンティティでは何も生成せずに終わるようにしている。
     */
    public static boolean isEquippedWith(ResourceKey<Enchantment> key, LivingEntity entity) {
        Holder<Enchantment> holder = null;
        for (EquipmentSlot slot : EQUIPMENT_SLOTS) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            if (holder == null) {
                holder = getEnchantmentHolder(key, entity).orElse(null);
                if (holder == null) return false;
            }
            if (holder.value().matchingSlot(slot) && stack.getEnchantmentLevel(holder) > 0) return true;
        }
        return false;
    }

    // ServerLifecycleHooks.getCurrentServerからレジストリを取得し，エンチャントレベルを取得する
    public static int getEnchantmentLevel(ResourceKey<Enchantment> key, ItemStack stack) {
        return getRegistryAccess()
                .map(access -> getEnchantmentLevel(key, stack, access))
                .orElse(0);
    }

    public static int getEnchantmentLevel(ResourceKey<Enchantment> key, ItemStack stack, Level level) {
        return getEnchantmentLevel(key, stack, level.registryAccess());
    }

    public static int getEnchantmentLevel(
            ResourceKey<Enchantment> key, ItemStack stack, HolderLookup.Provider provider) {
        return getEnchantmentLevel(key, stack, provider.lookupOrThrow(Registries.ENCHANTMENT));
    }

    // GetEnchantmentLevelEventによる増減も含めたエンチャントレベルを取得する
    // 全エンチャントの一覧を作らず、調べたいものだけを問い合わせる
    public static int getEnchantmentLevel(
            ResourceKey<Enchantment> key, ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        if (stack.isEmpty()) return 0;
        return lookup.get(key).map(stack::getEnchantmentLevel).orElse(0);
    }

    public static int getEnchantmentLevel(ResourceKey<Enchantment> key, ItemEnchantments enchantments) {
        for (var entry : enchantments.entrySet()) {
            if (entry.getKey().is(key)) return entry.getIntValue();
        }
        return 0;
    }

    public static ItemEnchantments getAllEnchantments(ItemStack stack) {
        return getRegistryAccess()
                .map(access -> stack.getAllEnchantments(access.lookupOrThrow(Registries.ENCHANTMENT)))
                .orElse(ItemEnchantments.EMPTY);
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
