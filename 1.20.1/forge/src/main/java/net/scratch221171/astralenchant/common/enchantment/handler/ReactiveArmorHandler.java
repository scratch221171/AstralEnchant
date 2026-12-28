package net.scratch221171.astralenchant.common.enchantment.handler;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.ConfigIdList;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import net.scratch221171.astralenchant.config.ServerConfig;

public class ReactiveArmorHandler {
    private static final ConfigIdList<TagKey<DamageType>> DISABLED_TAGS = new ConfigIdList<>(
            "tags for Reactive Armor",
            ServerConfig.EnchantmentSettings.ReactiveArmor.DISABLED_TAG,
            id -> TagKey.create(Registries.DAMAGE_TYPE, id));

    public static void disableDamageTag(Entity entity, DamageSource source) {
        if (!(entity instanceof LivingEntity victim) || victim.level().isClientSide) return;
        if (!AEUtil.isEquippedWith(AEEnchantments.REACTIVE_ARMOR, victim)) return;
        var accessor = (IDamageSourceExtension) source;
        DISABLED_TAGS.get().forEach(accessor::astralenchant$addDisabledTag);
    }
}
