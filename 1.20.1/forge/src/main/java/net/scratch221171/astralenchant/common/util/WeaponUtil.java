package net.scratch221171.astralenchant.common.util;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.scratch221171.astralenchant.common.enchantment.handler.ReprisalHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.mixin.AbstractArrowAccessor;

/** 1.21以降のDamageSource#getWeaponItemの代わり */
public final class WeaponUtil {
    private static final List<ResourceKey<Enchantment>> PROJECTILE_ENCHANTMENTS =
            List.of(AEEnchantments.NULLIFICATION, AEEnchantments.REPRISAL);

    private WeaponUtil() {}

    public static int getEnchantmentLevel(ResourceKey<Enchantment> key, DamageSource source) {
        if (source instanceof ReprisalHandler.FollowUpSource followUp) {
            return getEnchantmentLevel(key, followUp.getOriginal());
        }
        if (!(source.getEntity() instanceof LivingEntity owner) || owner.level().isClientSide) return 0;
        var direct = source.getDirectEntity();
        if (direct instanceof LivingEntity attacker) {
            return AEUtil.getEnchantmentLevel(key, attacker.getMainHandItem());
        }
        if (!(direct instanceof Projectile)) return 0;
        int level = direct.getPersistentData().getInt(key.location().toString());
        if (level > 0 || !(direct instanceof AbstractArrow arrow)) return level;
        // 投げた武器は、拾ったときに手に入るアイテムとして残っている
        return AEUtil.getEnchantmentLevel(key, ((AbstractArrowAccessor) arrow).astralenchant$getPickupItem());
    }

    // 1.20.1の矢や銃の弾は、どの武器から撃たれたかを覚えていない
    public static void markProjectile(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof Projectile projectile)
                || !(projectile.getOwner() instanceof LivingEntity shooter)) return;

        ItemStack weapon;
        if (projectile.getType().is(AETags.Entities.WEAPON_PROJECTILES)) {
            weapon = findWeaponOf(projectile, shooter);
        } else if (projectile instanceof AbstractArrow && !(projectile instanceof ThrownTrident)) {
            weapon = findProjectileWeapon(shooter);
        } else {
            return;
        }
        for (var key : PROJECTILE_ENCHANTMENTS) {
            int level = AEUtil.getEnchantmentLevel(key, weapon);
            if (level > 0) projectile.getPersistentData().putInt(key.location().toString(), level);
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

    private static ItemStack findProjectileWeapon(LivingEntity shooter) {
        for (var stack : List.of(shooter.getUseItem(), shooter.getMainHandItem(), shooter.getOffhandItem())) {
            if (stack.getItem() instanceof ProjectileWeaponItem) return stack;
        }
        return ItemStack.EMPTY;
    }
}
