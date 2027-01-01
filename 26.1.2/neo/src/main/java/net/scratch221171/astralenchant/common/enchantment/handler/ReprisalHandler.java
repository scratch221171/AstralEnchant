package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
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
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import net.scratch221171.astralenchant.common.util.WeaponUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import net.scratch221171.astralenchant.mixin.ILivingEntityAccessor;
import net.scratch221171.astralenchant.mixin.IProjectileInvoker;
import org.jspecify.annotations.Nullable;

public class ReprisalHandler {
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

    private static final int MAX_STORED = 32;
    private static final int MAX_DATA_BYTES = 0x10000;

    private static final Map<ServerPlayer, Window> WINDOWS = new IdentityHashMap<>();
    private static final List<Hit> HITS = new ArrayList<>();
    private static boolean striking = false;
    private static @Nullable Return current;
    private static boolean tickingEffects = false;
    private static @Nullable HeldWeapon heldWeapon;

    /** 攻撃に伴う炎上や効果は、ダメージとは別に、同じtickの間に与えられる */
    private static class Window {
        private DamageSource source;
        private CompoundTag attack;
        private int fireTicks;
        private float knockback;
        private final List<EarlyEffect> earlyEffects = new ArrayList<>();
    }

    private record EarlyEffect(
            MobEffectInstance effect, @Nullable Entity cause) {}

    private record Hit(DamageSource source, ServerPlayer attacker, LivingEntity target, int level) {}

    /** 返している最中の攻撃 */
    private static class Return {
        private final LivingEntity target;
        private final ServerPlayer attacker;
        private final CompoundTag attack;
        private final float damage;
        private final Set<Holder<MobEffect>> effects = new HashSet<>();
        private @Nullable Projectile projectile;
        private boolean attempted;
        private boolean landed;

        private Return(Hit hit, CompoundTag attack) {
            this.target = hit.target;
            this.attacker = hit.attacker;
            this.attack = attack;
            this.damage = (float) (attack.getFloatOr(DAMAGE_KEY, 0) * getRatio());
        }
    }

    /** 覚えた武器を持たせている間、本来の武器を預かる */
    private record HeldWeapon(ServerPlayer owner, int slot, ItemStack stack) {}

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
        if (event.getOriginalDamage() <= 0 || !(event.getEntity() instanceof ServerPlayer player)) return;
        // 耐性や衝撃吸収で0になった攻撃は覚えるが、盾で防ぎきった攻撃は受けていないものとする
        if (event.getHealthDamage() <= 0 && event.getBlockedDamage() > 0) return;
        DamageSource source = event.getSource();
        if (source.getEntity() == null && source.getDirectEntity() == null) return;
        if (tickingEffects || isReturned(source, player)) return;
        if (AEUtil.getEnchantmentHolder(AEEnchantments.REPRISAL, player).isEmpty()) return;
        var type = source.typeHolder();
        if (type.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        type.unwrapKey().ifPresent(key -> {
            var window = WINDOWS.computeIfAbsent(player, p -> new Window());
            var attack = new CompoundTag();
            attack.putString(TYPE_KEY, key.identifier().toString());
            attack.putFloat(DAMAGE_KEY, event.getOriginalDamage());
            recordState(player, source, window, attack);
            recordMeans(player, source, attack);
            // 攻撃が当たる前に効果を付けるmodもある
            for (var early : window.earlyEffects) {
                if (isFromAttack(early.effect, early.cause, source)) saveEffect(attack, early.effect);
            }
            window.earlyEffects.clear();
            learn(player, attack);
            // ダメージ自体のノックバックは、この処理より先に与えられている
            if (window.knockback > 0) attack.putFloat(KNOCKBACK_KEY, window.knockback);
            window.knockback = 0;
            window.source = source;
            window.attack = attack;
        });
    }

    private static void recordState(ServerPlayer player, DamageSource source, Window window, CompoundTag attack) {
        // 矢や火の玉は当てる前に火を付け、モブは殴った後に火を付ける
        Entity direct = source.getDirectEntity();
        int fire = direct == null || direct instanceof Projectile ? window.fireTicks : 0;
        if (fire > 0) attack.putInt(FIRE_KEY, fire);
        if (source.is(DamageTypeTags.IS_FREEZING)) attack.putInt(FROZEN_KEY, player.getTicksFrozen());
    }

    private static void recordMeans(ServerPlayer player, DamageSource source, CompoundTag attack) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof Projectile projectile) {
            var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, player.registryAccess());
            try {
                projectile.saveWithoutId(output);
            } catch (RuntimeException e) {
                Constants.LOGGER.warn("Could not save {}", EntityType.getKey(projectile.getType()), e);
                return;
            }
            CompoundTag data = output.buildResult();
            data.putString("id", EntityType.getKey(projectile.getType()).toString());
            data.remove("UUID");
            data.remove("Passengers");
            if (data.sizeInBytes() > MAX_DATA_BYTES) return;
            attack.put(PROJECTILE_KEY, data);
            if (source.getEntity() != null) {
                attack.store(ATTACKER_KEY, UUIDUtil.CODEC, source.getEntity().getUUID());
            }
        } else if (direct instanceof LivingEntity attacker
                && direct == source.getEntity()
                && isMelee(attacker, source)) {
            ItemStack.OPTIONAL_CODEC
                    .encodeStart(
                            player.registryAccess().createSerializationContext(NbtOps.INSTANCE),
                            attacker.getWeaponItem())
                    .result()
                    .filter(weapon -> weapon.sizeInBytes() <= MAX_DATA_BYTES)
                    .ifPresent(weapon -> attack.put(WEAPON_KEY, weapon));
        }
    }

    private static boolean isMelee(LivingEntity attacker, DamageSource source) {
        if (source.is(DamageTypes.MOB_ATTACK)
                || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO)
                || source.is(DamageTypes.PLAYER_ATTACK)) return true;
        // メイスや槍は、武器ごとに違うダメージになる
        DamageSource weapon = attacker.getWeaponItem().getDamageSource(attacker, () -> null);
        return weapon != null && weapon.typeHolder().equals(source.typeHolder());
    }

    private static void learn(ServerPlayer player, CompoundTag attack) {
        ListTag learned = getLearned(player);
        learned.add(0, attack);
        while (learned.size() > MAX_STORED) learned.remove(learned.size() - 1);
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
        if (current != null && current.target == event.getEntity()) {
            current.effects.add(event.getEffectInstance().getEffect());
        }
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
        if (isReturned(source, target)) return;
        if (target == attacker || target.level().isClientSide()) return;

        int level = WeaponUtil.getEnchantmentLevel(AEEnchantments.REPRISAL, source);
        if (level <= 0) return;
        if (event.getOriginalDamage() > 0) HITS.add(new Hit(source, attacker, target, level));
    }

    public static void strike(ServerTickEvent.Post event) {
        var hits = List.copyOf(HITS);
        HITS.clear();
        hits.forEach(ReprisalHandler::strike);
        WINDOWS.clear();
    }

    private static void strike(Hit hit) {
        LivingEntity target = hit.target;
        ServerPlayer attacker = hit.attacker;
        if (getRatio() <= 0) return;
        if (!(target.level() instanceof ServerLevel level)) return;
        if (attacker.isRemoved() || attacker.isDeadOrDying() || attacker.level() != target.level()) return;

        ListTag learned = getLearned(attacker);
        while (learned.size() > getCapacity(hit.level)) learned.remove(learned.size() - 1);
        var attacks = learned.copy();
        learned.clear();
        for (int i = attacks.size() - 1; i >= 0; i--) {
            if (target.isRemoved() || target.isDeadOrDying() || attacker.isRemoved() || attacker.isDeadOrDying())
                return;
            if (attacks.get(i) instanceof CompoundTag attack) returnAttack(level, hit, attack);
        }
    }

    private static void returnAttack(ServerLevel level, Hit hit, CompoundTag attack) {
        LivingEntity target = hit.target;
        // 元の攻撃の無敵時間に阻まれないようにする
        int invulnerableTime = target.invulnerableTime;
        float lastHurt = ((ILivingEntityAccessor) target).astralenchant$getLastHurt();
        target.invulnerableTime = 0;
        var returned = new Return(hit, attack);
        current = returned;
        striking = true;
        try {
            boolean returnedByMeans = false;
            if (attack.contains(WEAPON_KEY)) {
                // 覚えた後に、その武器を追加していたmodが外されていることもある
                ItemStack weapon = ItemStack.OPTIONAL_CODEC
                        .parse(
                                level.registryAccess().createSerializationContext(NbtOps.INSTANCE),
                                attack.get(WEAPON_KEY))
                        .result()
                        .orElse(ItemStack.EMPTY);
                returnedByMeans = tryReturn(returned, WEAPON_KEY, () -> attackWith(weapon, hit));
            } else if (attack.contains(PROJECTILE_KEY)) {
                returnedByMeans = tryReturn(returned, PROJECTILE_KEY, () -> hitWithProjectile(level, returned));
            }
            if (!returnedByMeans) hurtWithType(level, hit, attack, returned.damage);
            current = null;
            if (returned.landed && !target.isRemoved() && !target.isDeadOrDying()) {
                inflictInstantEffects(level, returned);
                inflict(level, returned);
            }
        } finally {
            current = null;
            striking = false;
            target.invulnerableTime = invulnerableTime;
            ((ILivingEntityAccessor) target).astralenchant$setLastHurt(lastHurt);
        }
    }

    /** 作り直した弾や他のmodの武器は、想定外の使い方をされて例外を出すことがある */
    private static boolean tryReturn(Return returned, String key, Runnable action) {
        float health = returned.target.getHealth();
        try {
            action.run();
        } catch (RuntimeException e) {
            Constants.LOGGER.warn(
                    "Could not return {}",
                    returned.attack.getCompoundOrEmpty(key).get("id"),
                    e);
        }
        // 独自の方法で当たりを調べる弾や、独自の殴り方をする武器は、ここまでで何も起こさない
        if (returned.attempted || !returned.effects.isEmpty() || returned.target.getHealth() != health) return true;
        returned.projectile = null;
        return false;
    }

    /** 弾の「当たった処理」だけを動かす。飛ばすと、外れたり、途中で別のものに当たったりする */
    private static void hitWithProjectile(ServerLevel level, Return returned) {
        ServerPlayer attacker = returned.attacker;
        LivingEntity target = returned.target;
        CompoundTag data = returned.attack.getCompoundOrEmpty(PROJECTILE_KEY).copy();
        // 撃った相手を追う弾は、追う相手も入れ替える
        replaceUUID(data, attacker.getUUID(), target.getUUID());
        if (getUUID(returned.attack, ATTACKER_KEY) != null) {
            replaceUUID(data, getUUID(returned.attack, ATTACKER_KEY), attacker.getUUID());
        }
        var entity = EntityType.create(
                        TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data),
                        level,
                        EntitySpawnReason.LOAD)
                .orElse(null);
        // 保存できない弾は、読み込むと自分で消える
        if (!(entity instanceof Projectile projectile) || projectile.isRemoved()) return;

        Vec3 eye = attacker.getEyePosition();
        Vec3 center = target.getBoundingBox().getCenter();
        Vec3 path = center.subtract(eye);
        Vec3 direction = path.lengthSqr() < 1.0E-4 ? attacker.getLookAngle() : path.normalize();
        Vec3 position = target.getBoundingBox().clip(eye, center).orElse(center);
        projectile.setPos(position);
        projectile.setOldPosAndRot();
        // 矢のダメージは速さで決まるので、速さは変えない
        projectile.setDeltaMovement(
                direction.scale(projectile.getDeltaMovement().length()));
        projectile.setOwner(attacker);
        if (projectile instanceof AbstractArrow arrow) arrow.pickup = AbstractArrow.Pickup.DISALLOWED;

        returned.projectile = projectile;
        var result = new EntityHitResult(target, position);
        if (!EventHooks.onProjectileImpact(projectile, result)) {
            ((IProjectileInvoker) projectile).astralenchant$onHit(result);
        } else {
            returned.attempted = true;
        }
        projectile.discard();
    }

    private static void replaceUUID(CompoundTag data, UUID from, UUID to) {
        for (String key : List.copyOf(data.keySet())) {
            if (from.equals(getUUID(data, key))) {
                data.store(key, UUIDUtil.CODEC, to);
            } else if (data.get(key) instanceof CompoundTag child) {
                replaceUUID(child, from, to);
            }
        }
    }

    private static @Nullable UUID getUUID(CompoundTag data, String key) {
        return data.getIntArray(key)
                .filter(ints -> ints.length == 4)
                .map(UUIDUtil::uuidFromIntArray)
                .orElse(null);
    }

    /** 武器に付いたmodの処理も動くよう、本物の近接攻撃として殴る */
    private static void attackWith(ItemStack weapon, Hit hit) {
        ServerPlayer attacker = hit.attacker;
        var accessor = (ILivingEntityAccessor) attacker;
        var inventory = attacker.getInventory();
        int slot = inventory.getSelectedSlot();
        int strength = accessor.astralenchant$getAttackStrengthTicker();
        var movement = attacker.getDeltaMovement();
        boolean sprinting = attacker.isSprinting();
        // 本来の武器を返した後に壊れると、代わりに左手のアイテムが消されてしまう
        if (weapon.isDamageableItem()) weapon.setDamageValue(0);
        heldWeapon = new HeldWeapon(attacker, slot, inventory.getSelectedItem());
        inventory.setSelectedItem(weapon);
        accessor.astralenchant$setAttackStrengthTicker(1000);
        try {
            attacker.attack(hit.target);
        } finally {
            giveBackWeapon(attacker);
            accessor.astralenchant$setAttackStrengthTicker(strength);
            attacker.setDeltaMovement(movement);
            attacker.setSprinting(sprinting);
        }
    }

    /** 反撃で倒れると、その場で持ち物が落ちる。覚えた武器の方が落ちて本来の武器が消えないように、その前にも呼ばれる */
    public static void giveBackWeapon(LivingEntity owner) {
        if (heldWeapon == null || heldWeapon.owner != owner) return;
        heldWeapon.owner.getInventory().getNonEquipmentItems().set(heldWeapon.slot, heldWeapon.stack);
        heldWeapon = null;
    }

    private static void hurtWithType(ServerLevel level, Hit hit, CompoundTag attack, float damage) {
        // 覚えた後に、その種類を追加していたmodが外されていることもある
        var id = Identifier.tryParse(getType(attack));
        if (id == null) return;
        LivingEntity target = hit.target;
        level.registryAccess()
                .lookupOrThrow(Registries.DAMAGE_TYPE)
                .get(ResourceKey.create(Registries.DAMAGE_TYPE, id))
                .ifPresent(type -> {
                    var movement = target.getDeltaMovement();
                    if (!target.hurtServer(level, new FollowUpSource(type, hit), damage)) return;
                    target.setDeltaMovement(movement);
                    float knockback = attack.getFloatOr(KNOCKBACK_KEY, 0);
                    if (knockback <= 0) return;
                    target.knockback(
                            knockback, hit.attacker.getX() - target.getX(), hit.attacker.getZ() - target.getZ());
                });
    }

    private static int getCapacity(int level) {
        return level * ServerConfig.EnchantmentSettings.Reprisal.ATTACKS_PER_LEVEL.getAsInt();
    }

    private static double getRatio() {
        return ServerConfig.EnchantmentSettings.Reprisal.RETURNED_DAMAGE_RATIO.getAsDouble();
    }

    private static boolean isReturned(DamageSource source, LivingEntity target) {
        return current != null && (current.target == target || isFromProjectile(source));
    }

    private static boolean isFromProjectile(DamageSource source) {
        return current != null && current.projectile != null && source.getDirectEntity() == current.projectile;
    }

    public static void reduceDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (!isReturned(event.getSource(), target)) return;
        if (target == current.attacker) {
            event.setCanceled(true);
        } else if (current.projectile == null && !current.attempted) {
            // 敵の強さは武器だけでは決まらないので、受けたダメージを基準にする
            event.setAmount(current.damage);
        } else {
            event.setAmount((float) (event.getAmount() * getRatio()));
        }
        if (target == current.target) current.attempted = true;
    }

    public static void confirmReturn(LivingDamageEvent.Post event) {
        if (current == null || current.target != event.getEntity()) return;
        current.landed = true;
        // 直撃の後の爆発なども当たるようにする
        current.target.invulnerableTime = 0;
    }

    /** 毒の瓶などを近くの相手に返しても、自分は巻き込まれない */
    public static void protectAttacker(MobEffectEvent.Applicable event) {
        if (current == null || current.projectile == null || event.getEntity() != current.attacker) return;
        if (event.getEffectInstance().getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /** 弾や武器が付けた即時効果は次のtickに発動し、無敵時間に弱められてしまうので、先に発動させる */
    private static void inflictInstantEffects(ServerLevel level, Return returned) {
        for (var type : returned.effects) {
            MobEffectInstance effect = returned.target.getEffect(type);
            if (effect == null || !type.value().isInstantenous()) continue;
            returned.target.removeEffect(type);
            inflict(level, returned.attacker, returned.target, effect);
        }
    }

    private static void inflict(ServerLevel level, Return returned) {
        LivingEntity target = returned.target;
        CompoundTag attack = returned.attack;
        int fire = attack.getIntOr(FIRE_KEY, 0);
        if (fire > 0) target.igniteForTicks(fire);
        int frozen = attack.getIntOr(FROZEN_KEY, 0);
        if (frozen > target.getTicksFrozen() && target.canFreeze()) target.setTicksFrozen(frozen);

        CompoundTag effects = attack.getCompoundOrEmpty(EFFECTS_KEY);
        for (String key : List.copyOf(effects.keySet())) {
            // 効果を追加していたmodが外されていることもある
            MobEffectInstance.CODEC
                    .parse(NbtOps.INSTANCE, effects.get(key))
                    .result()
                    .filter(effect -> !returned.effects.contains(effect.getEffect()))
                    .ifPresent(effect -> inflict(level, returned.attacker, target, effect));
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
        if (event.getSource() instanceof FollowUpSource
                || event.getEntity() instanceof EnderMan && isFromProjectile(event.getSource())) {
            ((IDamageSourceExtension) event.getSource()).astralenchant$addDisabledTag(DamageTypeTags.IS_PROJECTILE);
        }
    }

    /** 攻撃した相手以外を巻き込まない */
    public static void preventSweep(SweepAttackEvent event) {
        if (striking) event.setSweeping(false);
    }

    /** 火の玉などを返しても、周りのブロックは壊さない */
    public static void protectBlocks(ExplosionEvent.Detonate event) {
        if (striking && !event.getLevel().isClientSide())
            event.getAffectedBlocks().clear();
    }

    /** 攻撃されるたびに瞬間移動で避けるモブに、追撃の数だけ避ける機会を与えない */
    public static void preventDodge(EntityTeleportEvent.EnderEntity event) {
        if (striking) event.setCanceled(true);
    }
}
