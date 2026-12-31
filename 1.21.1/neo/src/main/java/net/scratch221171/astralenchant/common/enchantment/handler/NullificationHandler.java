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
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.ConfigIdList;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import net.scratch221171.astralenchant.common.util.WeaponUtil;
import net.scratch221171.astralenchant.config.ServerConfig;

public class NullificationHandler {
    private static final ConfigIdList<TagKey<DamageType>> EXTRA_TAGS = new ConfigIdList<>(
            "tags for Nullification",
            ServerConfig.EnchantmentSettings.Nullification.EXTRA_TAG,
            id -> TagKey.create(Registries.DAMAGE_TYPE, id));

    /**
     * 攻撃を受ける側が独自の処理で先に防いでしまうこともあるため、
     * タグが初めて調べられたときに{@link DamageSource}側から呼ばれる
     */
    public static void addDamageTag(DamageSource source) {
        if (!isNullifying(source)) return;
        var accessor = (IDamageSourceExtension) source;
        EXTRA_TAGS.get().forEach(accessor::astralenchant$addExtraTag);
    }

    private static boolean isNullifying(DamageSource source) {
        return WeaponUtil.getEnchantmentLevel(AEEnchantments.NULLIFICATION, source) > 0;
    }

    // バニラの無敵判定はこのイベントの前に終わっている
    public static void recheckInvulnerability(EntityInvulnerabilityCheckEvent event) {
        if (event.getOriginalInvulnerability()
                && isNullifying(event.getSource())
                && !isStillInvulnerable(event.getEntity(), event.getSource())) {
            event.setInvulnerable(false);
        }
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

    public static void spawnParticles(LivingIncomingDamageEvent event) {
        if (ReprisalHandler.isStriking()) return;
        var entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel serverLevel) || !isNullifying(event.getSource())) return;
        serverLevel.sendParticles(
                ParticleTypes.END_ROD, entity.getX(), entity.getY(), entity.getZ(), 10, 0f, 1f, 0f, 0.04f);
    }
}
