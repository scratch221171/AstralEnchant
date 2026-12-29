package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.ConfigIdList;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import net.scratch221171.astralenchant.config.ServerConfig;
import org.jspecify.annotations.Nullable;

public class NullificationHandler {
    private static final String PROJECTILE_KEY = ModUtils.loc("nullification").toString();
    private static final ConfigIdList<TagKey<DamageType>> EXTRA_TAGS = new ConfigIdList<>(
            "tags for Nullification",
            ServerConfig.EnchantmentSettings.Nullification.EXTRA_TAG,
            id -> TagKey.create(Registries.DAMAGE_TYPE, id));

    /**
     * 帰無の付いた武器による攻撃に、貫通のタグを付ける。
     * 攻撃を受ける側が独自の処理で先に防いでしまうこともあるため、被弾したときではなく、
     * 攻撃のタグが初めて調べられたときに{@link DamageSource}側から呼ばれる。
     */
    public static void addDamageTag(DamageSource source) {
        if (!isNullifying(source)) return;
        var accessor = (IDamageSourceExtension) source;
        EXTRA_TAGS.get().forEach(accessor::astralenchant$addExtraTag);
    }

    private static boolean isNullifying(DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity attacker)
                || attacker.level().isClientSide()) return false;
        if (source.getDirectEntity() instanceof Projectile projectile
                && projectile.getPersistentData().getBooleanOr(PROJECTILE_KEY, false)) return true;
        return isNullifying(source.getWeaponItem(), attacker);
    }

    private static boolean isNullifying(@Nullable ItemStack weapon, LivingEntity attacker) {
        if (weapon == null || weapon.isEmpty()) return false;
        return AEUtil.getEnchantmentHolder(AEEnchantments.NULLIFICATION, attacker)
                .map(holder -> weapon.getEnchantmentLevel(holder) > 0)
                .orElse(false);
    }

    // 銃の弾などは、矢と違ってどの武器から撃たれたかを覚えていないので、撃った瞬間に印を付けておく
    public static void markProjectile(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof Projectile projectile) || !projectile.is(AETags.Entities.WEAPON_PROJECTILES))
            return;
        if (projectile.getOwner() instanceof LivingEntity shooter
                && isNullifying(findWeaponOf(projectile, shooter), shooter)) {
            projectile.getPersistentData().putBoolean(PROJECTILE_KEY, true);
        }
    }

    // 撃った武器は、飛び道具と同じmodのアイテムのはず
    private static ItemStack findWeaponOf(Projectile projectile, LivingEntity shooter) {
        var namespace =
                BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType()).getNamespace();
        for (var stack : List.of(shooter.getMainHandItem(), shooter.getOffhandItem())) {
            if (!stack.isEmpty()
                    && BuiltInRegistries.ITEM
                            .getKey(stack.getItem())
                            .getNamespace()
                            .equals(namespace)) return stack;
        }
        return ItemStack.EMPTY;
    }

    // バニラの無敵判定はこのイベントの前に終わっているため、タグを付けた後の状態で判定し直す
    public static void recheckInvulnerability(EntityInvulnerabilityCheckEvent event) {
        if (event.getOriginalInvulnerability()
                && isNullifying(event.getSource())
                && !isStillInvulnerable(event.getEntity(), event.getSource())) {
            event.setInvulnerable(false);
        }
    }

    // Entity#isInvulnerableToBaseと同じ条件
    private static boolean isStillInvulnerable(Entity entity, DamageSource source) {
        return entity.isRemoved()
                || entity.isInvulnerable()
                        && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                        && !source.isCreativePlayer()
                || source.is(DamageTypeTags.IS_FIRE) && entity.fireImmune()
                || source.is(DamageTypeTags.IS_FALL) && entity.is(EntityTypeTags.FALL_DAMAGE_IMMUNE);
    }

    // パーティクル
    public static void spawnParticles(LivingIncomingDamageEvent event) {
        var entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel serverLevel) || !isNullifying(event.getSource())) return;
        serverLevel.sendParticles(
                ParticleTypes.END_ROD, entity.getX(), entity.getY(), entity.getZ(), 10, 0f, 1f, 0f, 0.04f);
    }
}
