package net.scratch221171.astralenchant.common;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.registry.AEAttributes;

/** このmodの属性を、エンティティに持たせて実際に効かせる。 */
public final class AttributeEvents {
    private AttributeEvents() {}

    @Mod.EventBusSubscriber(modid = Constants.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void onAttributeModification(EntityAttributeModificationEvent e) {
            add(e, EntityType.PLAYER, AEAttributes.COOLDOWN_DURATION.get());
            add(e, EntityType.PLAYER, AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER.get());
            add(e, EntityType.PLAYER, AEAttributes.BLOCK_BREAK_SPEED.get());
            for (var type : e.getTypes()) {
                add(e, type, AEAttributes.SAFE_FALL_DISTANCE.get());
            }
        }

        private static void add(
                EntityAttributeModificationEvent e, EntityType<? extends LivingEntity> type, Attribute attribute) {
            if (!e.has(type, attribute)) e.add(type, attribute);
        }
    }

    @Mod.EventBusSubscriber(modid = Constants.MODID)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void onBreakSpeed(PlayerEvent.BreakSpeed e) {
            var instance = e.getEntity().getAttribute(AEAttributes.BLOCK_BREAK_SPEED.get());
            if (instance != null) e.setNewSpeed((float) (e.getNewSpeed() * instance.getValue()));
        }

        @SubscribeEvent
        public static void onFall(LivingFallEvent e) {
            var instance = e.getEntity().getAttribute(AEAttributes.SAFE_FALL_DISTANCE.get());
            if (instance == null) return;
            // バニラの計算には元の値(3ブロック)が含まれているので、増減した分だけを差し引く
            double extra = instance.getValue() - instance.getAttribute().getDefaultValue();
            if (extra != 0) e.setDistance((float) (e.getDistance() - extra));
        }
    }
}
