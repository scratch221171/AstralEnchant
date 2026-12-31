package net.scratch221171.astralenchant.common.enchantment.handler;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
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

    public static void spawnParticles(LivingHurtEvent event) {
        if (ReprisalHandler.isStriking()) return;
        var entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel serverLevel) || !isNullifying(event.getSource())) return;
        serverLevel.sendParticles(
                ParticleTypes.END_ROD, entity.getX(), entity.getY(), entity.getZ(), 10, 0f, 1f, 0f, 0.04f);
    }
}
