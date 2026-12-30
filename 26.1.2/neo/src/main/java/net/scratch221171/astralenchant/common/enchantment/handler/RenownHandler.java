package net.scratch221171.astralenchant.common.enchantment.handler;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.config.ServerConfig;

public class RenownHandler {
    /** 全部の進捗を調べるのは重い */
    private static final Map<UUID, Integer> ADVANCEMENT_COUNTS = new HashMap<>();

    public static void preventTargeting(LivingChangeTargetEvent event) {
        if (!(event.getNewAboutToBeSetTarget() instanceof ServerPlayer player)) return;
        LivingEntity mob = event.getEntity();
        if (mob.getLastHurtByMob() == player) return;

        int level = AEUtil.getEnchantmentLevel(
                AEEnchantments.RENOWN, player.getItemBySlot(EquipmentSlot.HEAD), player.level());
        if (level <= 0 || mob.is(Tags.EntityTypes.BOSSES)) return;
        if (mob.getMaxHealth() <= getMaxHealth(level, countAdvancements(player))) event.setCanceled(true);
    }

    /** これ以下の最大体力のモブは襲ってこない */
    private static double getMaxHealth(int level, int advancements) {
        return level * Math.pow(advancements, 2) / ServerConfig.EnchantmentSettings.Renown.HEALTH_DIVISOR.getAsDouble();
    }

    // レシピの解放も進捗の一種なので、画面に表示されるものだけを数える
    private static int countAdvancements(ServerPlayer player) {
        return ADVANCEMENT_COUNTS.computeIfAbsent(player.getUUID(), uuid -> {
            int count = 0;
            for (var advancement : player.level().getServer().getAdvancements().getAllAdvancements()) {
                if (advancement.value().display().isPresent()
                        && player.getAdvancements()
                                .getOrStartProgress(advancement)
                                .isDone()) count++;
            }
            return count;
        });
    }

    public static void forgetCount(AdvancementEvent.AdvancementEarnEvent event) {
        ADVANCEMENT_COUNTS.remove(event.getEntity().getUUID());
    }

    public static void forgetCount(AdvancementEvent.AdvancementProgressEvent event) {
        if (event.getProgressType() == AdvancementEvent.AdvancementProgressEvent.ProgressType.REVOKE) {
            ADVANCEMENT_COUNTS.remove(event.getEntity().getUUID());
        }
    }

    // ログインしたときと、データパックを読み込み直したとき
    public static void forgetCount(OnDatapackSyncEvent event) {
        event.getRelevantPlayers().forEach(player -> ADVANCEMENT_COUNTS.remove(player.getUUID()));
    }
}
