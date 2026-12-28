package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.ConfigIdList;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import net.scratch221171.astralenchant.config.ServerConfig;
import net.scratch221171.astralenchant.mixin.ThrownTridentAccessor;

public class NullificationHandler {
    private static final String PROJECTILE_KEY = ModUtils.loc("nullification").toString();
    private static final ConfigIdList<TagKey<DamageType>> EXTRA_TAGS = new ConfigIdList<>(
            "tags for Nullification",
            ServerConfig.EnchantmentSettings.Nullification.EXTRA_TAG,
            id -> TagKey.create(Registries.DAMAGE_TYPE, id));

    public static void addDamageTag(Entity victim, DamageSource source) {
        if (victim.level().isClientSide || !(source.getEntity() instanceof LivingEntity)) return;
        if (!isNullifying(source)) return;
        var accessor = (IDamageSourceExtension) source;
        EXTRA_TAGS.get().forEach(accessor::astralenchant$addExtraTag);
    }

    // 攻撃に使われた武器に帰無が付いているか。1.21以降のDamageSource#getWeaponItemに相当する
    private static boolean isNullifying(DamageSource source) {
        var direct = source.getDirectEntity();
        if (direct instanceof LivingEntity attacker) return isNullifying(attacker.getMainHandItem());
        if (direct instanceof ThrownTrident trident)
            return isNullifying(((ThrownTridentAccessor) trident).astralenchant$getTridentItem());
        return direct instanceof AbstractArrow arrow
                && arrow.getPersistentData().getBoolean(PROJECTILE_KEY);
    }

    private static boolean isNullifying(ItemStack weapon) {
        return AEUtil.getEnchantmentLevel(AEEnchantments.NULLIFICATION, weapon) > 0;
    }

    // 1.20.1の矢はどの弓から撃たれたかを覚えていないので、撃った瞬間に印を付けておく
    public static void markProjectile(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow) || arrow instanceof ThrownTrident) return;
        if (!(arrow.getOwner() instanceof LivingEntity shooter)) return;
        if (isNullifying(findProjectileWeapon(shooter)))
            arrow.getPersistentData().putBoolean(PROJECTILE_KEY, true);
    }

    private static ItemStack findProjectileWeapon(LivingEntity shooter) {
        for (var stack : List.of(shooter.getUseItem(), shooter.getMainHandItem(), shooter.getOffhandItem())) {
            if (stack.getItem() instanceof ProjectileWeaponItem) return stack;
        }
        return ItemStack.EMPTY;
    }

    // パーティクル
    public static void spawnParticles(LivingHurtEvent event) {
        var entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel serverLevel) || !isNullifying(event.getSource())) return;
        serverLevel.sendParticles(
                ParticleTypes.END_ROD, entity.getX(), entity.getY(), entity.getZ(), 10, 0f, 1f, 0f, 0.04f);
    }
}
