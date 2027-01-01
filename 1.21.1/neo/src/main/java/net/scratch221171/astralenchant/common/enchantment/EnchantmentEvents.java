package net.scratch221171.astralenchant.common.enchantment;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.enchantment.handler.*;
import net.scratch221171.astralenchant.common.event.ItemSetEnchantmentEvent;
import net.scratch221171.astralenchant.common.util.IDamageSourceExtension;
import net.scratch221171.astralenchant.common.util.WeaponUtil;

@EventBusSubscriber(modid = Constants.MODID)
public class EnchantmentEvents {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    private static void onEnchantmentChange(ItemSetEnchantmentEvent e) {
        CurseOfEnchantmentHandler.cancelChange(e);
    }

    @SubscribeEvent
    private static void onGrindstoneTake(GrindstoneEvent.OnTakeItem e) {
        CurseOfEnchantmentHandler.clearXp(e);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    private static void onBlockBreak(BlockEvent.BreakEvent e) {
        FeatherTouchHandler.createStack(e);
    }

    // 他のmodが取り消した破壊を数えない
    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void onBlockBreakLast(BlockEvent.BreakEvent e) {
        AlmightyHandler.triggerAdvancement(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    private static void onBlockDrops(BlockDropsEvent e) {
        FeatherTouchHandler.setDrop(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void onBlockDropsChanged(BlockDropsEvent e) {
        FeatherTouchHandler.keepSavedDrop(e);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent e) {
        WeaponUtil.markProjectile(e);
        ElectrificationHandler.markProjectile(e);
    }

    // 落ちたアイテムを直接回収するmodより先に、中身を入れておく
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItemJoinLevel(EntityJoinLevelEvent e) {
        FeatherTouchHandler.recordOwnDrop(e);
    }

    @SubscribeEvent
    private static void onTickPost(ServerTickEvent.Post e) {
        FeatherTouchHandler.clearCache(e);
        ReprisalHandler.strike(e);
        ElectrificationHandler.endTick();
    }

    @SubscribeEvent
    private static void onEnderTeleport(EntityTeleportEvent.EnderEntity e) {
        ReprisalHandler.preventDodge(e);
    }

    // 倒れたときに持ち物を預かるmodが防具を取り除いてしまう前に復活させる
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    private static void onLivingDeath(LivingDeathEvent e) {
        LastStandHandler.revivePlayer(e);
        if (!e.isCanceled()) ReprisalHandler.giveBackWeapon(e.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    private static void onPickupXp(PlayerXpEvent.PickupXp e) {
        OverMendingHandler.startPickup(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    private static void onPickupXpEnd(PlayerXpEvent.PickupXp e) {
        OverMendingHandler.endPickup();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    private static void onInvulnerabilityCheck(EntityInvulnerabilityCheckEvent e) {
        // starveやwitherなどのDamageSourceはDamageSources内で使い回されるため、
        // 前回の判定で付けたタグを必ず消してから、今回の攻撃者と被害者に応じて付け直す
        ((IDamageSourceExtension) e.getSource()).astralenchant$clearTagOverrides();
        NullificationHandler.recheckInvulnerability(e);
        ReactiveArmorHandler.disableDamageTag(e);
        ReprisalHandler.disableProjectileTag(e);
    }

    @SubscribeEvent
    private static void onIncomingDamage(LivingIncomingDamageEvent e) {
        NullificationHandler.spawnParticles(e);
    }

    // 他のmodがダメージを増やした後に、返す攻撃のダメージに揃える
    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void onIncomingDamageLast(LivingIncomingDamageEvent e) {
        ReprisalHandler.reduceDamage(e);
    }

    @SubscribeEvent
    private static void onSweepAttack(SweepAttackEvent e) {
        ReprisalHandler.preventSweep(e);
    }

    @SubscribeEvent
    private static void onExplosionDetonate(ExplosionEvent.Detonate e) {
        ReprisalHandler.protectBlocks(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void onDamagePre(LivingDamageEvent.Pre e) {
        ElectrificationHandler.reduceDamage(e);
    }

    // 他のmodの計算も含めた全体に掛ける
    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void onBreakSpeed(PlayerEvent.BreakSpeed e) {
        ElectrificationHandler.multiplyBreakSpeed(e);
    }

    @SubscribeEvent
    private static void onDamagePost(LivingDamageEvent.Post e) {
        ReprisalHandler.confirmReturn(e);
        ReprisalHandler.learn(e);
        ReprisalHandler.prepare(e);
    }

    @SubscribeEvent
    private static void onEffectApplicable(MobEffectEvent.Applicable e) {
        ReprisalHandler.protectAttacker(e);
    }

    @SubscribeEvent
    private static void onEffectAdded(MobEffectEvent.Added e) {
        ReprisalHandler.recordEffect(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    private static void onKnockback(LivingKnockBackEvent e) {
        ReprisalHandler.recordKnockback(e);
    }

    @SubscribeEvent
    private static void onPlayerClone(PlayerEvent.Clone e) {
        ReprisalHandler.keepLearned(e);
    }

    @SubscribeEvent
    private static void onChangeTarget(LivingChangeTargetEvent e) {
        RenownHandler.preventTargeting(e);
    }

    @SubscribeEvent
    private static void onAdvancementEarn(AdvancementEvent.AdvancementEarnEvent e) {
        RenownHandler.forgetCount(e);
    }

    @SubscribeEvent
    private static void onAdvancementProgress(AdvancementEvent.AdvancementProgressEvent e) {
        RenownHandler.forgetCount(e);
    }

    @SubscribeEvent
    private static void onDatapackSync(OnDatapackSyncEvent e) {
        RenownHandler.forgetCount(e);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    private static void onGetEnchantmentLevel(GetEnchantmentLevelEvent e) {
        OverloadHandler.modifyLevels(e);
    }

    @SubscribeEvent
    private static void onAttributeModification(EntityAttributeModificationEvent e) {
        ResilienceHandler.modifyDefaultAttributes(e);
        EndlessAppetiteHandler.modifyDefaultAttributes(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    private static void onAnvilUpdate(AnvilUpdateEvent e) {
        AffinityHandler.forceUncanceled(e);
        CurseOfEnchantmentHandler.forceCancel(e);
    }
}
