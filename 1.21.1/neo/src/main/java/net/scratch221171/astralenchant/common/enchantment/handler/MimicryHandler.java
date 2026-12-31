package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import net.scratch221171.astralenchant.common.util.WeaponUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import net.scratch221171.astralenchant.mixin.ILivingEntityAccessor;
import org.jspecify.annotations.Nullable;

public class MimicryHandler {
    /** 新しいものが先頭。この場所のデータは、死ぬと引き継がれずに消える */
    private static final String LEARNED_KEY = ModUtils.loc("learned_attacks").toString();

    private static final String TYPE_KEY = "type";
    private static final String DAMAGE_KEY = "damage";
    private static final String FIRE_KEY = "fire";
    private static final String FROZEN_KEY = "frozen";
    private static final String KNOCKBACK_KEY = "knockback";
    private static final String EFFECTS_KEY = "effects";
    private static final String PROJECTILE_KEY = "projectile";
    private static final String WEAPON_KEY = "weapon";
    private static final String ATTACKER_KEY = "attacker";

    private static final String RETURNED_KEY = ModUtils.loc("returned").toString();
    private static final int MAX_STORED = 16;
    private static final int MAX_DATA_BYTES = 0x10000;
    private static final int PROJECTILE_LIFETIME = 60;

    private static final Map<ServerPlayer, Window> WINDOWS = new IdentityHashMap<>();
    private static final List<Hit> HITS = new ArrayList<>();
    private static final List<ReturnedProjectile> PROJECTILES = new ArrayList<>();
    private static final Map<LivingEntity, Return> RETURNS = new IdentityHashMap<>();
    private static boolean striking = false;
    private static @Nullable Return meleeReturn;
    private static boolean tickingEffects = false;

    /** 攻撃に伴う炎上や効果は、ダメージとは別に、同じtickの間に与えられる */
    private static class Window {
        private DamageSource source;
        private CompoundTag attack;
        private int fireTicks;
        private final List<EarlyEffect> earlyEffects = new ArrayList<>();
    }

    private record EarlyEffect(
            MobEffectInstance effect, @Nullable Entity cause) {}

    private record Hit(DamageSource source, ServerPlayer attacker, LivingEntity target, float damage, int level) {}

    private record ReturnedProjectile(
            Projectile projectile, ServerPlayer attacker, CompoundTag attack, float damage, long expiresAt) {}

    /** 攻撃を返している相手。元の攻撃の無敵時間に阻まれないよう、tickの終わりまで無敵時間を消しておく */
    private static class Return {
        private final LivingEntity target;
        private final int invulnerableTime;
        private final float lastHurt;
        private final Set<Holder<MobEffect>> effects = new HashSet<>();
        private ServerPlayer attacker;
        private CompoundTag attack;
        private float damage;
        private boolean landed;

        private Return(LivingEntity target) {
            this.target = target;
            this.invulnerableTime = target.invulnerableTime;
            this.lastHurt = ((ILivingEntityAccessor) target).astralenchant$getLastHurt();
        }
    }

    /** 攻撃者が直接当てたことにすると、「直接殴ったとき」に発動する他のmodの効果が追撃の数だけ繰り返されてしまう */
    public static class FollowUpSource extends DamageSource {
        private final DamageSource original;

        private FollowUpSource(Holder<DamageType> type, Hit hit) {
            super(type, null, hit.attacker, hit.attacker.position());
            this.original = hit.source;
        }

        public DamageSource getOriginal() {
            return original;
        }
    }

    public static boolean isStriking() {
        return striking;
    }

    public static void learn(LivingDamageEvent.Post event) {
        if (event.getNewDamage() <= 0 || !(event.getEntity() instanceof ServerPlayer player)) return;
        DamageSource source = event.getSource();
        if (source.getEntity() == null && source.getDirectEntity() == null) return;
        if (tickingEffects || isReturned(source, player)) return;
        if (AEUtil.getEnchantmentHolder(AEEnchantments.MIMICRY, player).isEmpty()) return;
        var type = source.typeHolder();
        if (type.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        type.unwrapKey().ifPresent(key -> {
            var window = WINDOWS.computeIfAbsent(player, p -> new Window());
            var attack = new CompoundTag();
            attack.putString(TYPE_KEY, key.location().toString());
            attack.putFloat(DAMAGE_KEY, event.getOriginalDamage());
            recordState(player, source, window, attack);
            recordMeans(player, source, attack);
            // 攻撃が当たる前に効果を付けるmodもある
            for (var early : window.earlyEffects) {
                if (isFromAttack(early.effect, early.cause, source)) saveEffect(attack, early.effect);
            }
            window.earlyEffects.clear();
            learn(player, attack);
            window.source = source;
            window.attack = attack;
        });
    }

    private static void recordState(ServerPlayer player, DamageSource source, Window window, CompoundTag attack) {
        // 矢や火の玉は当てる前に火を付け、モブは殴った後に火を付ける
        Entity direct = source.getDirectEntity();
        int fire = direct == null || direct instanceof Projectile ? window.fireTicks : 0;
        // 火の中に居続けている間は、火を付け直す処理が呼ばれない
        if (direct == null && source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypes.ON_FIRE)) {
            fire = Math.max(fire, player.getRemainingFireTicks());
        }
        if (fire > 0) attack.putInt(FIRE_KEY, fire);
        if (source.is(DamageTypeTags.IS_FREEZING)) attack.putInt(FROZEN_KEY, player.getTicksFrozen());
    }

    private static void recordMeans(ServerPlayer player, DamageSource source, CompoundTag attack) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof Projectile projectile) {
            var data = new CompoundTag();
            projectile.saveWithoutId(data);
            data.putString("id", EntityType.getKey(projectile.getType()).toString());
            data.remove("UUID");
            data.remove("Passengers");
            if (data.sizeInBytes() > MAX_DATA_BYTES) return;
            attack.put(PROJECTILE_KEY, data);
            if (source.getEntity() != null)
                attack.putUUID(ATTACKER_KEY, source.getEntity().getUUID());
        } else if (direct instanceof LivingEntity attacker && direct == source.getEntity() && isMelee(source)) {
            Tag weapon = attacker.getWeaponItem().saveOptional(player.registryAccess());
            if (weapon.sizeInBytes() <= MAX_DATA_BYTES) attack.put(WEAPON_KEY, weapon);
        }
    }

    private static boolean isMelee(DamageSource source) {
        return source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO)
                || source.is(DamageTypes.PLAYER_ATTACK);
    }

    private static void learn(ServerPlayer player, CompoundTag attack) {
        ListTag learned = getLearned(player);
        learned.add(0, attack);
        while (learned.size() > MAX_STORED) learned.remove(learned.size() - 1);
        player.getPersistentData().put(LEARNED_KEY, learned);
    }

    private static String getType(CompoundTag attack) {
        return attack.getString(TYPE_KEY);
    }

    private static ListTag getLearned(ServerPlayer player) {
        return player.getPersistentData().getList(LEARNED_KEY, Tag.TAG_COMPOUND);
    }

    /** エンドから戻るときも体が作り直されるので、死んだとき以外は引き継ぐ */
    public static void keepLearned(PlayerEvent.Clone event) {
        if (event.isWasDeath()) return;
        Tag learned = event.getOriginal().getPersistentData().get(LEARNED_KEY);
        if (learned != null) event.getEntity().getPersistentData().put(LEARNED_KEY, learned.copy());
    }

    public static void recordFire(ServerPlayer player, int ticks) {
        var window = WINDOWS.computeIfAbsent(player, p -> new Window());
        window.fireTicks = Math.max(window.fireTicks, ticks);
        if (window.attack == null) return;
        window.attack.putInt(FIRE_KEY, Math.max(window.attack.getInt(FIRE_KEY), ticks));
    }

    public static void recordEffect(MobEffectEvent.Added event) {
        Return returned = RETURNS.get(event.getEntity());
        if (returned != null) returned.effects.add(event.getEffectInstance().getEffect());
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var window = WINDOWS.computeIfAbsent(player, p -> new Window());
        var effect = new MobEffectInstance(event.getEffectInstance());
        Entity cause = event.getEffectSource();
        if (window.attack != null && isFromAttack(effect, cause, window.source)) {
            saveEffect(window.attack, effect);
        } else {
            window.earlyEffects.add(new EarlyEffect(effect, cause));
        }
    }

    /** 攻撃を受けたことで発動した、自分の装備などの効果は含めない */
    private static boolean isFromAttack(MobEffectInstance effect, @Nullable Entity cause, DamageSource source) {
        return cause == null
                ? effect.getEffect().value().getCategory() != MobEffectCategory.BENEFICIAL
                : cause == source.getEntity() || cause == source.getDirectEntity();
    }

    private static void saveEffect(CompoundTag attack, MobEffectInstance effect) {
        CompoundTag effects = attack.getCompound(EFFECTS_KEY);
        effect.getEffect().unwrapKey().ifPresent(key -> MobEffectInstance.CODEC
                .encodeStart(NbtOps.INSTANCE, effect)
                .result()
                .ifPresent(tag -> effects.put(key.location().toString(), tag)));
        attack.put(EFFECTS_KEY, effects);
    }

    public static void recordKnockback(LivingKnockBackEvent event) {
        Window window = getAttackedWindow(event.getEntity());
        if (window == null) return;
        float strength = window.attack.getFloat(KNOCKBACK_KEY);
        window.attack.putFloat(KNOCKBACK_KEY, strength + event.getStrength());
    }

    private static @Nullable Window getAttackedWindow(LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player)) return null;
        Window window = WINDOWS.get(player);
        return window == null || window.attack == null ? null : window;
    }

    public static void setTickingEffects(boolean ticking) {
        tickingEffects = ticking;
    }

    /** 処理の途中で次のダメージを与えると元の攻撃の計算が狂うので、覚えておくだけにする */
    public static void prepare(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        // 追撃で付けた効果のダメージからまた追撃が出ると、効果が延長され続けて終わらなくなる
        if (striking || tickingEffects || !(source.getEntity() instanceof ServerPlayer attacker)) return;
        LivingEntity target = event.getEntity();
        if (isReturned(source, target)) return;
        if (target == attacker || target.level().isClientSide) return;

        int level = WeaponUtil.getEnchantmentLevel(AEEnchantments.MIMICRY, source);
        if (level <= 0) return;
        if (event.getOriginalDamage() > 0)
            HITS.add(new Hit(source, attacker, target, event.getOriginalDamage(), level));
    }

    public static void strike(ServerTickEvent.Post event) {
        long time = event.getServer().overworld().getGameTime();
        PROJECTILES.removeIf(returned -> {
            if (time >= returned.expiresAt) returned.projectile.discard();
            return returned.projectile.isRemoved();
        });
        var hits = List.copyOf(HITS);
        HITS.clear();
        for (Hit hit : hits) strike(hit, time);
        List.copyOf(RETURNS.values()).forEach(MimicryHandler::finish);
        RETURNS.clear();
        WINDOWS.clear();
    }

    private static void strike(Hit hit, long time) {
        LivingEntity target = hit.target;
        ServerPlayer attacker = hit.attacker;
        if (target.isRemoved() || target.isDeadOrDying()) return;
        if (attacker.isRemoved() || attacker.isDeadOrDying() || attacker.level() != target.level()) return;

        ListTag learned = getLearned(attacker);
        while (learned.size() > hit.level) learned.remove(learned.size() - 1);
        if (learned.isEmpty() || !(learned.remove(0) instanceof CompoundTag attack)) return;
        float damage = getDamage(hit, attack);
        if (damage <= 0 || !Float.isFinite(damage)) return;

        if (attack.contains(PROJECTILE_KEY) && shoot(hit, attack, damage, time)) return;

        var returned = RETURNS.computeIfAbsent(target, Return::new);
        returned.attacker = attacker;
        returned.attack = attack;
        returned.damage = damage;
        meleeReturn = returned;
        striking = true;
        try {
            target.invulnerableTime = 0;
            if (attack.contains(WEAPON_KEY)) {
                attackWith(ItemStack.parseOptional(attacker.registryAccess(), attack.getCompound(WEAPON_KEY)), hit);
            } else {
                hurtWithType(hit, attack, damage);
            }
        } finally {
            striking = false;
            meleeReturn = null;
        }
    }

    private static boolean shoot(Hit hit, CompoundTag attack, float damage, long time) {
        ServerPlayer attacker = hit.attacker;
        LivingEntity target = hit.target;
        CompoundTag data = attack.getCompound(PROJECTILE_KEY).copy();
        // 撃った相手を追う弾は、追う相手も入れ替える
        replaceUUID(data, attacker.getUUID(), target.getUUID());
        if (attack.hasUUID(ATTACKER_KEY)) replaceUUID(data, attack.getUUID(ATTACKER_KEY), attacker.getUUID());
        var entity = EntityType.create(data, target.level()).orElse(null);
        if (!(entity instanceof Projectile projectile)) return false;

        Vec3 center = target.getBoundingBox().getCenter();
        Vec3 path = center.subtract(attacker.getEyePosition());
        Vec3 direction = path.lengthSqr() < 1.0E-4 ? attacker.getLookAngle() : path.normalize();
        Vec3 start = center.subtract(direction.scale(Math.min(path.length(), 2 + target.getBbWidth() / 2)));
        double speed = Math.max(1, projectile.getDeltaMovement().length());
        projectile.setPos(start.x, start.y - projectile.getBbHeight() / 2, start.z);
        projectile.setOldPosAndRot();
        projectile.setDeltaMovement(direction.scale(speed));
        projectile.setOwner(attacker);
        projectile.getPersistentData().putBoolean(RETURNED_KEY, true);
        if (projectile instanceof AbstractArrow arrow) arrow.pickup = AbstractArrow.Pickup.DISALLOWED;

        var returned = new ReturnedProjectile(projectile, attacker, attack, damage, time + PROJECTILE_LIFETIME);
        PROJECTILES.add(returned);
        if (target.level().addFreshEntity(projectile)) return true;
        PROJECTILES.remove(returned);
        return false;
    }

    private static void replaceUUID(CompoundTag data, UUID from, UUID to) {
        for (String key : List.copyOf(data.getAllKeys())) {
            if (data.hasUUID(key) && data.getUUID(key).equals(from)) {
                data.putUUID(key, to);
            } else if (data.get(key) instanceof CompoundTag child) {
                replaceUUID(child, from, to);
            }
        }
    }

    /** 武器に付いたmodの処理も動くよう、本物の近接攻撃として殴る */
    private static void attackWith(ItemStack weapon, Hit hit) {
        ServerPlayer attacker = hit.attacker;
        var accessor = (ILivingEntityAccessor) attacker;
        var inventory = attacker.getInventory();
        int slot = inventory.selected;
        ItemStack held = inventory.items.get(slot);
        int strength = accessor.astralenchant$getAttackStrengthTicker();
        var movement = attacker.getDeltaMovement();
        boolean sprinting = attacker.isSprinting();
        inventory.items.set(slot, weapon);
        accessor.astralenchant$setAttackStrengthTicker(1000);
        try {
            attacker.attack(hit.target);
        } finally {
            inventory.items.set(slot, held);
            accessor.astralenchant$setAttackStrengthTicker(strength);
            attacker.setDeltaMovement(movement);
            attacker.setSprinting(sprinting);
        }
    }

    private static void hurtWithType(Hit hit, CompoundTag attack, float damage) {
        // 覚えた後に、その種類を追加していたmodが外されていることもある
        var id = ResourceLocation.tryParse(getType(attack));
        if (id == null) return;
        LivingEntity target = hit.target;
        target.level()
                .registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolder(ResourceKey.create(Registries.DAMAGE_TYPE, id))
                .ifPresent(type -> {
                    var movement = target.getDeltaMovement();
                    if (!target.hurt(new FollowUpSource(type, hit), damage)) return;
                    target.setDeltaMovement(movement);
                    float knockback = attack.getFloat(KNOCKBACK_KEY);
                    if (knockback <= 0) return;
                    target.knockback(
                            knockback, hit.attacker.getX() - target.getX(), hit.attacker.getZ() - target.getZ());
                });
    }

    private static boolean isReturned(DamageSource source, LivingEntity target) {
        return meleeReturn != null && meleeReturn.target == target
                || source.getDirectEntity() instanceof Projectile projectile && isReturned(projectile);
    }

    private static boolean isReturned(Entity projectile) {
        return projectile.getPersistentData().getBoolean(RETURNED_KEY);
    }

    private static @Nullable ReturnedProjectile findProjectile(@Nullable Entity entity) {
        for (var returned : PROJECTILES) {
            if (returned.projectile == entity) return returned;
        }
        return null;
    }

    public static void ignoreInvulnerableTime(EntityInvulnerabilityCheckEvent event) {
        if (!(event.getEntity() instanceof LivingEntity target) || target.level().isClientSide) return;
        if (findProjectile(event.getSource().getDirectEntity()) == null) return;
        RETURNS.computeIfAbsent(target, Return::new);
        target.invulnerableTime = 0;
    }

    public static void reduceDamage(LivingIncomingDamageEvent event) {
        if (meleeReturn != null && meleeReturn.target == event.getEntity()) {
            event.setAmount(meleeReturn.damage);
            return;
        }
        var returned = findProjectile(event.getSource().getDirectEntity());
        if (returned == null) return;
        if (event.getEntity() == returned.attacker) {
            event.setCanceled(true);
        } else if (event.getSource().is(DamageTypeTags.IS_EXPLOSION)) {
            // 爆発から離れているほど弱くなるのは、そのままにする
            event.setAmount(Math.min(event.getAmount(), returned.damage));
        } else {
            event.setAmount(returned.damage);
        }
    }

    public static void confirmReturn(LivingDamageEvent.Post event) {
        LivingEntity target = event.getEntity();
        Return returned = RETURNS.get(target);
        if (returned == null || !isReturned(event.getSource(), target)) return;
        var projectile = findProjectile(event.getSource().getDirectEntity());
        if (projectile != null) {
            returned.attacker = projectile.attacker;
            returned.attack = projectile.attack;
            // 矢はエンダーマンに当たっても消えないので、何度も当たらないようにする
            if (target instanceof EnderMan) projectile.projectile.discard();
        }
        returned.landed = true;
        target.invulnerableTime = 0;
    }

    /** 弾や武器が自分で与えなかった分だけを、記録から補う */
    private static void finish(Return returned) {
        LivingEntity target = returned.target;
        if (returned.landed && returned.attack != null && !target.isRemoved() && !target.isDeadOrDying()) {
            inflictInstantEffects(returned);
            inflict(returned);
        }
        target.invulnerableTime = returned.invulnerableTime;
        ((ILivingEntityAccessor) target).astralenchant$setLastHurt(returned.lastHurt);
    }

    /** 弾や武器が付けた即時効果は次のtickに発動し、無敵時間に弱められてしまうので、先に発動させる */
    private static void inflictInstantEffects(Return returned) {
        for (var type : returned.effects) {
            MobEffectInstance effect = returned.target.getEffect(type);
            if (effect == null || !type.value().isInstantenous()) continue;
            returned.target.removeEffect(type);
            inflict(returned.attacker, returned.target, effect);
        }
    }

    private static float getDamage(Hit hit, CompoundTag attack) {
        double weight = ServerConfig.EnchantmentSettings.Mimicry.RECEIVED_DAMAGE_WEIGHT.getAsDouble();
        return (float) (ServerConfig.EnchantmentSettings.Mimicry.RETURNED_DAMAGE_RATIO.getAsDouble()
                * Math.pow(attack.getFloat(DAMAGE_KEY), weight)
                * Math.pow(hit.damage, 1 - weight));
    }

    private static void inflict(Return returned) {
        LivingEntity target = returned.target;
        CompoundTag attack = returned.attack;
        int fire = attack.getInt(FIRE_KEY);
        if (fire > 0) target.igniteForTicks(fire);
        int frozen = attack.getInt(FROZEN_KEY);
        if (frozen > target.getTicksFrozen() && target.canFreeze()) target.setTicksFrozen(frozen);

        CompoundTag effects = attack.getCompound(EFFECTS_KEY);
        for (String key : List.copyOf(effects.getAllKeys())) {
            // 効果を追加していたmodが外されていることもある
            MobEffectInstance.CODEC
                    .parse(NbtOps.INSTANCE, effects.get(key))
                    .result()
                    .filter(effect -> !returned.effects.contains(effect.getEffect()))
                    .ifPresent(effect -> inflict(returned.attacker, target, effect));
        }
    }

    private static void inflict(ServerPlayer attacker, LivingEntity target, MobEffectInstance effect) {
        if (target.isDeadOrDying()) return;
        if (!effect.getEffect().value().isInstantenous()) {
            target.addEffect(effect, attacker);
        } else if (target.canBeAffected(effect)) {
            // 次のtickに任せると、元の攻撃の後の無敵時間に阻まれる
            target.invulnerableTime = 0;
            effect.getEffect().value().applyInstantenousEffect(null, null, target, effect.getAmplifier(), 1);
        }
    }

    /** 飛び道具の扱いのままだと、エンダーマンが攻撃されるたびに逃げてしまう */
    public static void disableProjectileTag(EntityInvulnerabilityCheckEvent event) {
        if (event.getSource() instanceof FollowUpSource
                || event.getEntity() instanceof EnderMan
                        && findProjectile(event.getSource().getDirectEntity()) != null) {
            ((IDamageSourceExtension) event.getSource()).astralenchant$addDisabledTag(DamageTypeTags.IS_PROJECTILE);
        }
    }

    /** 攻撃した相手以外を巻き込まない */
    public static void preventSweep(SweepAttackEvent event) {
        if (striking) event.setSweeping(false);
    }

    /** 火の玉などを返しても、周りのブロックは壊さない */
    public static void protectBlocks(ExplosionEvent.Detonate event) {
        Entity source = event.getExplosion().getDirectSourceEntity();
        if (source != null && isReturned(source)) event.getAffectedBlocks().clear();
    }

    /** 返した弾の残り時間は保存されないので、読み込み直されたら消す */
    public static void discardUnloaded(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getEntity() instanceof Projectile projectile && isReturned(projectile)) {
            event.setCanceled(true);
        }
    }

    /** 攻撃されるたびに瞬間移動で避けるモブに、追撃の数だけ避ける機会を与えない */
    public static void preventDodge(EntityTeleportEvent.EnderEntity event) {
        if (striking) event.setCanceled(true);
    }
}
