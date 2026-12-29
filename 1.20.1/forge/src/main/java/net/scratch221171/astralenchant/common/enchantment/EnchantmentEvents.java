package net.scratch221171.astralenchant.common.enchantment;

import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.GrindstoneEvent;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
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
import net.scratch221171.astralenchant.common.enchantment.handler.LastStandHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.NullificationHandler;
import net.scratch221171.astralenchant.common.event.ItemSetEnchantmentEvent;

/**
 * エンチャントの効果に関するイベント。
 * 無敵判定は{@code EntityMixin}、ブロックのドロップは{@code BlockMixin}、
 * エンチャントレベルの増減は{@code ItemStackMixin}から直接呼び出す(1.20.1には対応するイベントが無いため)。
 */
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
        if (e.phase == TickEvent.Phase.END) FeatherTouchHandler.clearCache();
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent e) {
        LastStandHandler.revivePlayer(e);
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent e) {
        NullificationHandler.spawnParticles(e);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent e) {
        NullificationHandler.markProjectile(e);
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
