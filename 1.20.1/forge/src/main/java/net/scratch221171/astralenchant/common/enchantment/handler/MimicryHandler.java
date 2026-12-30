package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import net.scratch221171.astralenchant.common.util.WeaponUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import net.scratch221171.astralenchant.mixin.ILivingEntityAccessor;

public class MimicryHandler {
    /** 新しいものが先頭 */
    private static final String LEARNED_KEY =
            ModUtils.loc("learned_damage_types").toString();

    /** 軽減される前のダメージは攻撃の初めにしか分からず、当たったかどうかは終わるまで分からない */
    private static final List<Hit> ATTACKS = new ArrayList<>();

    private static final List<Hit> HITS = new ArrayList<>();
    private static boolean striking = false;

    private record Hit(DamageSource source, ServerPlayer attacker, LivingEntity target, float amount, int types) {}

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

    public static void learn(LivingDamageEvent event) {
        if (event.getAmount() <= 0 || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (AEUtil.getEnchantment(AEEnchantments.MIMICRY).isEmpty()) return;
        var type = event.getSource().typeHolder();
        if (type.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        type.unwrapKey().ifPresent(key -> learn(player, key.location().toString()));
    }

    private static void learn(ServerPlayer player, String type) {
        ListTag learned = getLearned(player);
        // 燃えているときなど、同じ種類を受け続けることが多い
        if (!learned.isEmpty() && learned.getString(0).equals(type)) return;
        learned.removeIf(tag -> tag.getAsString().equals(type));
        learned.add(0, StringTag.valueOf(type));

        // この名前のタグの中身だけが、死んだ後の体に引き継がれる
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(LEARNED_KEY, learned);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    private static ListTag getLearned(ServerPlayer player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getList(LEARNED_KEY, Tag.TAG_STRING);
    }

    public static void prepare(LivingAttackEvent event) {
        DamageSource source = event.getSource();
        if (striking || !(source.getEntity() instanceof ServerPlayer attacker)) return;
        LivingEntity target = event.getEntity();
        if (target == attacker || target.level().isClientSide) return;

        int level = WeaponUtil.getEnchantmentLevel(AEEnchantments.MIMICRY, source);
        if (level <= 0) return;
        float amount =
                (float) (event.getAmount() * ServerConfig.EnchantmentSettings.Mimicry.DAMAGE_RATIO.getAsDouble());
        int types = level * ServerConfig.EnchantmentSettings.Mimicry.TYPES_PER_LEVEL.getAsInt();
        if (amount > 0 && types > 0) ATTACKS.add(new Hit(source, attacker, target, amount, types));
    }

    /** 処理の途中で次のダメージを与えると元の攻撃の計算が狂うので、覚えておくだけにする */
    public static void confirm(LivingDamageEvent event) {
        for (int i = ATTACKS.size() - 1; i >= 0; i--) {
            Hit attack = ATTACKS.get(i);
            if (attack.source != event.getSource() || attack.target != event.getEntity()) continue;
            HITS.add(ATTACKS.remove(i));
            return;
        }
    }

    public static void strike() {
        ATTACKS.clear();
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
        if (learned.isEmpty() || target.isRemoved() || target.isDeadOrDying()) return;

        var accessor = (ILivingEntityAccessor) target;
        var types = target.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        var movement = target.getDeltaMovement();
        int invulnerableTime = target.invulnerableTime;
        float lastHurt = accessor.astralenchant$getLastHurt();
        boolean silent = target.isSilent();

        int remaining = hit.types;
        for (Tag tag : learned) {
            if (remaining <= 0 || target.isDeadOrDying()) break;
            // 覚えた後に、その種類を追加していたmodが外されていることもある
            var id = ResourceLocation.tryParse(tag.getAsString());
            var type = id == null
                    ? null
                    : types.getHolder(ResourceKey.create(Registries.DAMAGE_TYPE, id))
                            .orElse(null);
            if (type == null) continue;
            remaining--;

            target.invulnerableTime = 0;
            // 追撃の数だけ悲鳴が重ならないようにする。倒したときの声は残す
            target.setSilent(silent || target.getHealth() > hit.amount);
            target.hurt(new FollowUpSource(type, hit), hit.amount);
        }

        target.setSilent(silent);
        target.setDeltaMovement(movement);
        target.invulnerableTime = invulnerableTime;
        accessor.astralenchant$setLastHurt(lastHurt);
    }

    /** 飛び道具の扱いのままだと、エンダーマンが攻撃されるたびに逃げてしまう */
    public static void disableProjectileTag(DamageSource source) {
        if (source instanceof FollowUpSource) {
            ((IDamageSourceExtension) source).astralenchant$addDisabledTag(DamageTypeTags.IS_PROJECTILE);
        }
    }

    /** 攻撃されるたびに瞬間移動で避けるモブに、追撃の数だけ避ける機会を与えない */
    public static void preventDodge(EntityTeleportEvent.EnderEntity event) {
        if (striking) event.setCanceled(true);
    }
}
