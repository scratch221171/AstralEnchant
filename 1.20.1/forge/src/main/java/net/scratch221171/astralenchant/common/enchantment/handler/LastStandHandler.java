package net.scratch221171.astralenchant.common.enchantment.handler;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.registry.AECriteriaTriggers;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;

public class LastStandHandler {

    /** @return 復活させたならtrue */
    public static boolean revivePlayer(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof Player player)) return false;
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && !ServerConfig.EnchantmentSettings.LastStand.IGNORE_BYPASSES_INVULNERABILITY_TAG.getAsBoolean())
            return false;

        int sum = 0;
        for (ItemStack armor : player.getArmorSlots()) {
            sum += AEUtil.getEnchantmentLevel(AEEnchantments.LAST_STAND, armor);
        }
        if (sum == 0) return false;

        double consumed = getConsumed(player.experienceLevel, sum);

        if (player.experienceLevel - consumed < 0) return false;
        player.giveExperienceLevels((int) Math.floor(-consumed));
        player.setHealth((float) ServerConfig.EnchantmentSettings.LastStand.RECOVER_HEALTH.getAsDouble());

        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.TOTEM_OF_UNDYING,
                    player.getX(),
                    player.getY() + 1.0D,
                    player.getZ(),
                    30,
                    0.5,
                    0.5,
                    0.5,
                    0.1);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        if (player instanceof ServerPlayer serverPlayer) AECriteriaTriggers.LAST_STAND.trigger(serverPlayer);
        return true;
    }

    private static double getConsumed(int currentXPLevel, int enchantmentLevel) {
        double baseCost = ServerConfig.EnchantmentSettings.LastStand.BASE_COST.getAsDouble();
        double costRate = ServerConfig.EnchantmentSettings.LastStand.COST_RATE.getAsDouble();
        double maxCost = ServerConfig.EnchantmentSettings.LastStand.MAX_COST.getAsDouble();
        return Math.min(
                maxCost, currentXPLevel * (costRate / Math.pow(enchantmentLevel, 0.5)) + baseCost / enchantmentLevel);
    }
}
