package net.scratch221171.astralenchant.common.util;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.scratch221171.astralenchant.common.enchantment.handler.ReprisalHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AETags;

public final class WeaponUtil {
    private static final List<ResourceKey<Enchantment>> PROJECTILE_ENCHANTMENTS =
            List.of(AEEnchantments.NULLIFICATION, AEEnchantments.REPRISAL);

    private WeaponUtil() {}

    public static int getEnchantmentLevel(ResourceKey<Enchantment> key, DamageSource source) {
        if (source instanceof ReprisalHandler.FollowUpSource followUp) {
            return getEnchantmentLevel(key, followUp.getOriginal());
        }
        if (!(source.getEntity() instanceof LivingEntity attacker)
                || attacker.level().isClientSide()) return 0;
        if (source.getDirectEntity() instanceof Projectile projectile) {
            int level = projectile.getPersistentData().getIntOr(getId(key), 0);
            if (level > 0) return level;
        }
        ItemStack weapon = source.getWeaponItem();
        if (weapon == null || weapon.isEmpty()) return 0;
        return AEUtil.getEnchantmentLevel(key, weapon, attacker.level());
    }

    // 銃の弾などは、どの武器から撃たれたかを覚えていない
    public static void markProjectile(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof Projectile projectile)
                || !projectile.is(AETags.Entities.WEAPON_PROJECTILES)
                || !(projectile.getOwner() instanceof LivingEntity shooter)) return;

        ItemStack weapon = findWeaponOf(projectile, shooter);
        if (weapon.isEmpty()) return;
        for (var key : PROJECTILE_ENCHANTMENTS) {
            int level = AEUtil.getEnchantmentLevel(key, weapon, shooter.level());
            if (level > 0) projectile.getPersistentData().putInt(getId(key), level);
        }
    }

    private static ItemStack findWeaponOf(Projectile projectile, LivingEntity shooter) {
        for (var stack : List.of(shooter.getMainHandItem(), shooter.getOffhandItem())) {
            if (!stack.isEmpty() && isFromSameMod(projectile, stack.getItem())) return stack;
        }
        return ItemStack.EMPTY;
    }

    private static boolean isFromSameMod(Projectile projectile, Item item) {
        var projectileId = BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType());
        if (projectileId
                .getNamespace()
                .equals(BuiltInRegistries.ITEM.getKey(item).getNamespace())) return true;

        // アドオンの武器はIDの名前空間が本体と違うが、本体のクラスを継承している
        var projectileMod = projectile.getClass().getModule();
        if (projectileMod == Item.class.getModule()) return false;
        for (Class<?> type = item.getClass(); type != Item.class; type = type.getSuperclass()) {
            if (type.getModule() == projectileMod) return true;
        }
        return false;
    }

    private static String getId(ResourceKey<Enchantment> key) {
        return key.identifier().toString();
    }
}
