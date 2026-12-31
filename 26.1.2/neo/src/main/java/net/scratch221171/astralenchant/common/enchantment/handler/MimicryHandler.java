package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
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

    private static final Map<ServerPlayer, Window> WINDOWS = new IdentityHashMap<>();
    private static final List<Hit> HITS = new ArrayList<>();
    private static boolean striking = false;
    private static boolean tickingEffects = false;

    /** 攻撃に伴う炎上や効果は、ダメージとは別に、同じtickの間に与えられる */
    private static class Window {
        private DamageSource source;
        private CompoundTag attack;
        private int fireTicks;
        private final List<EarlyEffect> earlyEffects = new ArrayList<>();
        private float knockback;
    }

    private record EarlyEffect(
            MobEffectInstance effect, @Nullable Entity cause) {}

    private record Hit(DamageSource source, ServerPlayer attacker, LivingEntity target, float damage, int types) {}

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
        if (event.getHealthDamage() <= 0 || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (AEUtil.getEnchantmentHolder(AEEnchantments.MIMICRY, player).isEmpty()) return;
        DamageSource source = event.getSource();
        var type = source.typeHolder();
        if (type.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        type.unwrapKey().ifPresent(key -> {
            var window = WINDOWS.computeIfAbsent(player, p -> new Window());
            var attack = new CompoundTag();
            attack.putString(TYPE_KEY, key.identifier().toString());
            attack.putFloat(DAMAGE_KEY, event.getOriginalDamage());
            recordState(player, source, window, attack);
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
        // ダメージ自体のノックバックは、この処理より先に与えられている
        if (window.knockback > 0) attack.putFloat(KNOCKBACK_KEY, window.knockback);
        window.knockback = 0;
        if (source.is(DamageTypeTags.IS_FREEZING)) attack.putInt(FROZEN_KEY, player.getTicksFrozen());
    }

    private static void learn(ServerPlayer player, CompoundTag attack) {
        ListTag learned = getLearned(player);
        String type = getType(attack);
        learned.removeIf(
                tag -> tag instanceof CompoundTag other && getType(other).equals(type));
        learned.add(0, attack);
        player.getPersistentData().put(LEARNED_KEY, learned);
    }

    private static String getType(CompoundTag attack) {
        return attack.getStringOr(TYPE_KEY, "");
    }

    private static ListTag getLearned(ServerPlayer player) {
        return player.getPersistentData().getListOrEmpty(LEARNED_KEY);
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
        window.attack.putInt(FIRE_KEY, Math.max(window.attack.getIntOr(FIRE_KEY, 0), ticks));
    }

    public static void recordEffect(MobEffectEvent.Added event) {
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
        CompoundTag effects = attack.getCompoundOrEmpty(EFFECTS_KEY);
        effect.getEffect().unwrapKey().ifPresent(key -> MobEffectInstance.CODEC
                .encodeStart(NbtOps.INSTANCE, effect)
                .result()
                .ifPresent(tag -> effects.put(key.identifier().toString(), tag)));
        attack.put(EFFECTS_KEY, effects);
    }

    public static void recordKnockback(LivingKnockBackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var window = WINDOWS.computeIfAbsent(player, p -> new Window());
        if (window.attack == null) {
            window.knockback += event.getStrength();
            return;
        }
        float strength = window.attack.getFloatOr(KNOCKBACK_KEY, 0);
        window.attack.putFloat(KNOCKBACK_KEY, strength + event.getStrength());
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
        if (target == attacker || target.level().isClientSide()) return;

        int level = WeaponUtil.getEnchantmentLevel(AEEnchantments.MIMICRY, source);
        if (level <= 0) return;
        int types = level * ServerConfig.EnchantmentSettings.Mimicry.TYPES_PER_LEVEL.getAsInt();
        if (event.getOriginalDamage() > 0 && types > 0)
            HITS.add(new Hit(source, attacker, target, event.getOriginalDamage(), types));
    }

    public static void strike(ServerTickEvent.Post event) {
        strikeAll();
        WINDOWS.clear();
    }

    private static void strikeAll() {
        if (HITS.isEmpty()) return;
        var hits = List.copyOf(HITS);
        HITS.clear();
        striking = true;
        try {
            hits.forEach(MimicryHandler::strike);
        } finally {
            striking = false;
        }
    }

    private static void strike(Hit hit) {
        LivingEntity target = hit.target;
        ListTag learned = getLearned(hit.attacker);
        if (learned.isEmpty()
                || target.isRemoved()
                || target.isDeadOrDying()
                || !(target.level() instanceof ServerLevel level)) return;

        var accessor = (ILivingEntityAccessor) target;
        var types = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
        var movement = target.getDeltaMovement();
        int invulnerableTime = target.invulnerableTime;
        float lastHurt = accessor.astralenchant$getLastHurt();
        boolean silent = target.isSilent();

        int remaining = hit.types;
        // 追撃を反射されると、その間にも新しい攻撃を覚える
        for (Tag tag : List.copyOf(learned)) {
            if (!(tag instanceof CompoundTag attack)) continue;
            if (remaining <= 0 || target.isDeadOrDying()) break;
            // 覚えた後に、その種類を追加していたmodが外されていることもある
            var id = Identifier.tryParse(getType(attack));
            var type = id == null
                    ? null
                    : types.get(ResourceKey.create(Registries.DAMAGE_TYPE, id)).orElse(null);
            if (type == null) continue;
            remaining--;
            float amount = getDamage(hit, attack);
            if (amount <= 0 || !Float.isFinite(amount)) continue;

            target.invulnerableTime = 0;
            // 追撃の数だけ悲鳴が重ならないようにする。倒したときの声は残す
            target.setSilent(silent || target.getHealth() > amount);
            boolean damaged = target.hurtServer(level, new FollowUpSource(type, hit), amount);
            // ダメージ自体のノックバックも、受けたときの強さで与え直す
            target.setDeltaMovement(movement);
            if (damaged && !target.isDeadOrDying()) inflict(level, hit.attacker, target, attack);
            movement = target.getDeltaMovement();
        }

        target.setSilent(silent);
        target.invulnerableTime = invulnerableTime;
        accessor.astralenchant$setLastHurt(lastHurt);
    }

    private static float getDamage(Hit hit, CompoundTag attack) {
        double weight = ServerConfig.EnchantmentSettings.Mimicry.RECEIVED_DAMAGE_WEIGHT.getAsDouble();
        return (float) (ServerConfig.EnchantmentSettings.Mimicry.DAMAGE_RATIO.getAsDouble()
                * Math.pow(attack.getFloatOr(DAMAGE_KEY, 0), weight)
                * Math.pow(hit.damage, 1 - weight));
    }

    private static void inflict(ServerLevel level, ServerPlayer attacker, LivingEntity target, CompoundTag attack) {
        int fire = attack.getIntOr(FIRE_KEY, 0);
        if (fire > 0) target.igniteForTicks(fire);
        int frozen = attack.getIntOr(FROZEN_KEY, 0);
        if (frozen > target.getTicksFrozen() && target.canFreeze()) target.setTicksFrozen(frozen);
        float knockback = attack.getFloatOr(KNOCKBACK_KEY, 0);
        if (knockback > 0) {
            target.knockback(knockback, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
        }

        CompoundTag effects = attack.getCompoundOrEmpty(EFFECTS_KEY);
        for (String key : List.copyOf(effects.keySet())) {
            // 効果を追加していたmodが外されていることもある
            MobEffectInstance.CODEC
                    .parse(NbtOps.INSTANCE, effects.get(key))
                    .result()
                    .ifPresent(effect -> inflict(level, attacker, target, effect));
        }
    }

    private static void inflict(
            ServerLevel level, ServerPlayer attacker, LivingEntity target, MobEffectInstance effect) {
        if (target.isDeadOrDying()) return;
        if (!effect.getEffect().value().isInstantenous()) {
            target.addEffect(effect, attacker);
        } else if (target.canBeAffected(effect)) {
            // 次のtickに任せると、元の攻撃の後の無敵時間に阻まれる
            target.invulnerableTime = 0;
            effect.getEffect().value().applyInstantenousEffect(level, null, null, target, effect.getAmplifier(), 1);
        }
    }

    /** 飛び道具の扱いのままだと、エンダーマンが攻撃されるたびに逃げてしまう */
    public static void disableProjectileTag(EntityInvulnerabilityCheckEvent event) {
        if (event.getSource() instanceof FollowUpSource) {
            ((IDamageSourceExtension) event.getSource()).astralenchant$addDisabledTag(DamageTypeTags.IS_PROJECTILE);
        }
    }

    /** 攻撃されるたびに瞬間移動で避けるモブに、追撃の数だけ避ける機会を与えない */
    public static void preventDodge(EntityTeleportEvent.EnderEntity event) {
        if (striking) event.setCanceled(true);
    }
}
