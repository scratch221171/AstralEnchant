package net.scratch221171.astralenchant.common.enchantment.handler;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.ConfigIdList;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import net.scratch221171.astralenchant.config.ServerConfig;

public class NullificationHandler {
    private static final ConfigIdList<TagKey<DamageType>> EXTRA_TAGS = new ConfigIdList<>(
            "tags for Nullification",
            ServerConfig.EnchantmentSettings.Nullification.EXTRA_TAG,
            id -> TagKey.create(Registries.DAMAGE_TYPE, id));

    public static void addDamageTag(EntityInvulnerabilityCheckEvent event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide) return;
        var source = event.getSource();
        if (!(source.getEntity() instanceof LivingEntity attacker)) return;
        var weapon = source.getWeaponItem();
        if (weapon == null || weapon.isEmpty()) return;
        AEUtil.getEnchantmentHolder(AEEnchantments.NULLIFICATION, attacker).ifPresent(holder -> {
            if (weapon.getEnchantmentLevel(holder) <= 0) return;
            var accessor = (IDamageSourceExtension) source;
            EXTRA_TAGS.get().forEach(accessor::astralenchant$addExtraTag);

            // バニラの無敵判定はこのイベントの前に終わっているため、タグを付けた後の状態で判定し直す
            if (event.getOriginalInvulnerability() && !isStillInvulnerable(entity, source)) {
                event.setInvulnerable(false);
            }
        });
    }

    // Entity#isInvulnerableToと同じ条件
    private static boolean isStillInvulnerable(Entity entity, DamageSource source) {
        return entity.isRemoved()
                || entity.isInvulnerable()
                        && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                        && !source.isCreativePlayer()
                || source.is(DamageTypeTags.IS_FIRE) && entity.fireImmune()
                || source.is(DamageTypeTags.IS_FALL) && entity.getType().is(EntityTypeTags.FALL_DAMAGE_IMMUNE);
    }

    // パーティクル
    public static void spawnParticles(LivingIncomingDamageEvent event) {
        var entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel serverLevel)) return;
        var weapon = event.getSource().getWeaponItem();
        if (weapon == null || weapon.isEmpty()) return;
        AEUtil.getEnchantmentHolder(AEEnchantments.NULLIFICATION, entity).ifPresent(holder -> {
            if (weapon.getEnchantmentLevel(holder) <= 0) return;
            serverLevel.sendParticles(
                    ParticleTypes.END_ROD, entity.getX(), entity.getY(), entity.getZ(), 10, 0f, 1f, 0f, 0.04f);
        });
    }
}
