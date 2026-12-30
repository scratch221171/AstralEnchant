package net.scratch221171.astralenchant.common.entity;

import java.util.EnumSet;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.scores.PlayerTeam;
import net.scratch221171.astralenchant.common.registry.AEItems;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** 主人に付いていき、主人の敵だけを狙うヴェックス */
public class Familiar extends Vex implements OwnableEntity {
    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> OWNER =
            SynchedEntityData.defineId(Familiar.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);

    private static final String OWNER_KEY = "Owner";

    /** 主人の周りを飛び回る範囲({@link Vex.VexRandomMoveGoal})の外 */
    private static final double FOLLOW_START_DISTANCE = 12;

    private static final double FOLLOW_STOP_DISTANCE = 4;

    public Familiar(EntityType<? extends Familiar> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(5, new FollowOwnerGoal());

        targetSelector.removeAllGoals(goal -> true);
        targetSelector.addGoal(
                1, new AssistOwnerGoal(LivingEntity::getLastHurtByMob, LivingEntity::getLastHurtByMobTimestamp));
        targetSelector.addGoal(
                2, new AssistOwnerGoal(LivingEntity::getLastHurtMob, LivingEntity::getLastHurtMobTimestamp));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NonNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER, Optional.empty());
    }

    @Override
    protected void addAdditionalSaveData(@NonNull ValueOutput output) {
        super.addAdditionalSaveData(output);
        EntityReference.store(getOwnerReference(), output, OWNER_KEY);
    }

    @Override
    protected void readAdditionalSaveData(@NonNull ValueInput input) {
        super.readAdditionalSaveData(input);
        entityData.set(OWNER, Optional.ofNullable(EntityReference.read(input, OWNER_KEY)));
    }

    public void setOwner(Player owner) {
        entityData.set(OWNER, Optional.of(EntityReference.of(owner)));
    }

    @Override
    public @Nullable EntityReference<LivingEntity> getOwnerReference() {
        return entityData.get(OWNER).orElse(null);
    }

    /** {@link #getOwner}は、召喚したエヴォーカーを返すためのもの */
    private @Nullable Player getOwningPlayer() {
        var owner = getOwnerReference();
        return owner == null ? null : level().getPlayerByUUID(owner.getUUID());
    }

    @Override
    public @Nullable PlayerTeam getTeam() {
        Player owner = getOwningPlayer();
        return owner == null ? super.getTeam() : owner.getTeam();
    }

    /** 飛び回る範囲の中心 */
    @Override
    public @Nullable BlockPos getBoundOrigin() {
        Player owner = getOwningPlayer();
        return owner == null ? super.getBoundOrigin() : owner.blockPosition();
    }

    @Override
    public boolean canAttack(@NonNull LivingEntity target) {
        var owner = getOwnerReference();
        boolean isOnSameSide = owner != null
                && (owner.matches(target)
                        || target instanceof OwnableEntity pet && owner.equals(pet.getOwnerReference()));
        return !isOnSameSide && super.canAttack(target);
    }

    /** 近くの敵対的なヴェックスが攻撃されると、仲間として加勢させられる */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target == null || isEnemy(target)) super.setTarget(target);
    }

    private boolean isEnemy(LivingEntity target) {
        if (target == getLastHurtByMob()) return true;
        Player owner = getOwningPlayer();
        return owner != null && (target == owner.getLastHurtByMob() || target == owner.getLastHurtMob());
    }

    /** ゴーレムは、{@link Enemy}をすべて敵とみなす */
    public static boolean isIgnoredBy(LivingEntity attacker, @Nullable LivingEntity target) {
        return target instanceof Familiar && attacker instanceof AbstractGolem && !(attacker instanceof Enemy);
    }

    @Override
    public boolean isPreventingPlayerRest(@NonNull ServerLevel level, @NonNull Player player) {
        return false;
    }

    @Override
    protected void dropAllDeathLoot(@NonNull ServerLevel level, @NonNull DamageSource source) {}

    @Override
    public ItemStack getPickResult() {
        return AEItems.FAMILIAR_SPAWN_EGG.toStack();
    }

    private class FollowOwnerGoal extends Goal {
        FollowOwnerGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return isOwnerFartherThan(FOLLOW_START_DISTANCE);
        }

        @Override
        public boolean canContinueToUse() {
            return isOwnerFartherThan(FOLLOW_STOP_DISTANCE);
        }

        @Override
        public void tick() {
            Player owner = getOwningPlayer();
            if (owner == null) return;
            moveControl.setWantedPosition(owner.getX(), owner.getEyeY() + 1, owner.getZ(), 1);
            getLookControl().setLookAt(owner);
        }

        private boolean isOwnerFartherThan(double distance) {
            Player owner = getOwningPlayer();
            return getTarget() == null && owner != null && distanceToSqr(owner) > distance * distance;
        }
    }

    /** バニラの{@link net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal}などは、TamableAnimalにしか使えない */
    private class AssistOwnerGoal extends TargetGoal {
        private final Function<LivingEntity, @Nullable LivingEntity> enemyGetter;
        private final ToIntFunction<LivingEntity> timestampGetter;
        private int timestamp;

        AssistOwnerGoal(
                Function<LivingEntity, @Nullable LivingEntity> enemyGetter,
                ToIntFunction<LivingEntity> timestampGetter) {
            super(Familiar.this, false);
            this.enemyGetter = enemyGetter;
            this.timestampGetter = timestampGetter;
            setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            Player owner = getOwningPlayer();
            if (owner == null || timestampGetter.applyAsInt(owner) == timestamp) return false;
            targetMob = enemyGetter.apply(owner);
            return canAttack(targetMob, TargetingConditions.DEFAULT) && wantsToAttack(targetMob, owner);
        }

        @Override
        public void start() {
            setTarget(targetMob);
            Player owner = getOwningPlayer();
            if (owner != null) timestamp = timestampGetter.applyAsInt(owner);
            super.start();
        }

        /** {@link net.minecraft.world.entity.animal.wolf.Wolf#wantsToAttack}と同じ */
        private static boolean wantsToAttack(LivingEntity target, Player owner) {
            if (target instanceof Creeper || target instanceof ArmorStand) return false;
            if (target instanceof TamableAnimal animal && animal.isTame()) return false;
            if (target instanceof AbstractHorse horse && horse.isTamed()) return false;
            return !(target instanceof Player player) || owner.canHarmPlayer(player);
        }
    }
}
