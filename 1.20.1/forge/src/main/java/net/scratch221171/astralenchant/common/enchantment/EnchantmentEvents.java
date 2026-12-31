package net.scratch221171.astralenchant.common.enchantment;

import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.GrindstoneEvent;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.enchantment.handler.AffinityHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.AttributeEffectHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.CurseOfEnchantmentHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.EssenceOfEnchantmentHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.FeatherTouchHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.MimicryHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.NullificationHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.OverMendingHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.RenownHandler;
import net.scratch221171.astralenchant.common.event.ItemSetEnchantmentEvent;
import net.scratch221171.astralenchant.common.util.WeaponUtil;

@Mod.EventBusSubscriber(modid = Constants.MODID)
public class EnchantmentEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEnchantmentChange(ItemSetEnchantmentEvent e) {
        CurseOfEnchantmentHandler.cancelChange(e);
    }

    @SubscribeEvent
    public static void onGrindstoneTake(GrindstoneEvent.OnTakeItem e) {
        CurseOfEnchantmentHandler.clearXp(e);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBlockBreak(BlockEvent.BreakEvent e) {
        FeatherTouchHandler.createStack(e);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        FeatherTouchHandler.clearCache();
        MimicryHandler.strike();
    }

    @SubscribeEvent
    public static void onEnderTeleport(EntityTeleportEvent.EnderEntity e) {
        MimicryHandler.preventDodge(e);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPickupXp(PlayerXpEvent.PickupXp e) {
        OverMendingHandler.startPickup(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onPickupXpEnd(PlayerXpEvent.PickupXp e) {
        OverMendingHandler.endPickup();
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent e) {
        NullificationHandler.spawnParticles(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingAttack(LivingAttackEvent e) {
        MimicryHandler.prepare(e);
    }

    // 他のmodがダメージを変えたり無効にしたりした後の結果を使う
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent e) {
        MimicryHandler.learn(e);
        MimicryHandler.confirm(e);
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added e) {
        MimicryHandler.recordEffect(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onKnockback(LivingKnockBackEvent e) {
        MimicryHandler.recordKnockback(e);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone e) {
        MimicryHandler.keepLearned(e);
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent e) {
        RenownHandler.preventTargeting(e);
    }

    @SubscribeEvent
    public static void onAdvancementEarn(AdvancementEvent.AdvancementEarnEvent e) {
        RenownHandler.forgetCount(e);
    }

    @SubscribeEvent
    public static void onAdvancementProgress(AdvancementEvent.AdvancementProgressEvent e) {
        RenownHandler.forgetCount(e);
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent e) {
        RenownHandler.forgetCount(e);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent e) {
        WeaponUtil.markProjectile(e);
    }

    // 落ちたアイテムを直接回収するmodより先に、中身を入れておく
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onItemJoinLevel(EntityJoinLevelEvent e) {
        FeatherTouchHandler.recordOwnDrop(e);
    }

    @SubscribeEvent
    public static void onItemAttributeModifiers(ItemAttributeModifierEvent e) {
        AttributeEffectHandler.addModifiers(e);
    }

    // 他のmodやエンチャントが追加した属性も対象にするため、最後に処理する
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemAttributeModifiersLast(ItemAttributeModifierEvent e) {
        EssenceOfEnchantmentHandler.addBonuses(e);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void onAnvilUpdate(AnvilUpdateEvent e) {
        AffinityHandler.forceUncanceled(e);
        CurseOfEnchantmentHandler.forceCancel(e);
    }
}
