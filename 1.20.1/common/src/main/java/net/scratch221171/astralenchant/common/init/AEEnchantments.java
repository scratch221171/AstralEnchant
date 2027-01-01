package net.scratch221171.astralenchant.common.init;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntToDoubleFunction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;

/** 1.20.1のエンチャントはデータ駆動ではないので、ここには値だけを持ち、実体は各ローダー側で登録する */
public class AEEnchantments {
    private static final Map<ResourceKey<Enchantment>, Definition> LIST = new LinkedHashMap<>();

    public static Set<ResourceKey<Enchantment>> getAll() {
        return Collections.unmodifiableSet(LIST.keySet());
    }

    public static Definition getDefinition(ResourceKey<Enchantment> key) {
        return LIST.get(key);
    }

    public enum Target {
        ANY("Any Item"),
        WEAPON("weapon"),
        MINING_TOOL("digger"),
        DURABILITY("breakable"),
        ARMOR("armor"),
        HEAD_ARMOR("armor_head"),
        CHEST_ARMOR("armor_chest"),
        LEG_ARMOR("armor_legs"),
        FOOT_ARMOR("armor_feet"),
        TOOL_WEAPON_ARMOR("tool, weapon, armor");

        private final String displayName;

        Target(String displayName) {
            this.displayName = displayName;
        }

        public String displayName() {
            return displayName;
        }
    }

    public enum Slots {
        ANY("any", EquipmentSlot.values()),
        MAINHAND("mainhand", EquipmentSlot.MAINHAND),
        HAND("hand", EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND),
        ARMOR("armor", EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD),
        HEAD("head", EquipmentSlot.HEAD),
        CHEST("chest", EquipmentSlot.CHEST),
        LEGS("legs", EquipmentSlot.LEGS),
        FEET("feet", EquipmentSlot.FEET);

        private final String displayName;
        private final EquipmentSlot[] slots;

        Slots(String displayName, EquipmentSlot... slots) {
            this.displayName = displayName;
            this.slots = slots;
        }

        public String displayName() {
            return displayName;
        }

        public EquipmentSlot[] slots() {
            return slots.clone();
        }

        public boolean contains(EquipmentSlot slot) {
            for (EquipmentSlot s : slots) {
                if (s == slot) return true;
            }
            return false;
        }
    }

    public record AttributeEffect(
            ResourceKey<Attribute> attribute,
            AttributeModifier.Operation operation,
            IntToDoubleFunction amount,
            String amountText) {}

    /** @param anvilCost バニラの1.20.1ではレア度から決まるが、1.21版と同じコストになるようmixinで反映する */
    public record Definition(
            Target target,
            int maxLevel,
            int anvilCost,
            Slots slots,
            boolean curse,
            boolean onRandomLoot,
            List<AttributeEffect> attributeEffects) {
        public int minCost(int level) {
            return onRandomLoot ? 25 : 100 + 10 * (level - 1);
        }

        /** 宝箱などから出るもの以外は、全エンチャントから抽選するmodでも選ばれないよう、必ず最小値より小さくする */
        public int maxCost(int level) {
            return onRandomLoot ? 50 : 0;
        }
    }

    public static final ResourceKey<Enchantment>
            NULLIFICATION = create(ID.NULLIFICATION, Target.WEAPON, 1, 32, Slots.MAINHAND),
            LAST_STAND = create(ID.LAST_STAND, Target.ARMOR, 3, 32, Slots.ARMOR),
            ESSENCE_OF_ENCHANTMENT = create(ID.ESSENCE_OF_ENCHANTMENT, Target.ANY, 5, 32, Slots.ANY),
            RESILIENCE =
                    create(
                            ID.RESILIENCE,
                            Target.CHEST_ARMOR,
                            3,
                            16,
                            Slots.CHEST,
                            new AttributeEffect(
                                    AEAttributes.COOLDOWN_DURATION,
                                    AttributeModifier.Operation.MULTIPLY_BASE,
                                    level -> -0.1 * level,
                                    "-10%%+(-10%%)\\*(Lv-1)")),
            FEATHER_TOUCH = create(ID.FEATHER_TOUCH, Target.MINING_TOOL, 1, 16, Slots.MAINHAND),
            AFFINITY = create(ID.AFFINITY, Target.ANY, 1, 32, Slots.ANY),
            ENDLESS_APPETITE =
                    create(
                            ID.ENDLESS_APPETITE,
                            Target.CHEST_ARMOR,
                            3,
                            32,
                            Slots.CHEST,
                            new AttributeEffect(
                                    AEAttributes.FOOD_LEVEL_CAP_MULTIPLIER,
                                    AttributeModifier.Operation.MULTIPLY_TOTAL,
                                    level -> (double) level * level,
                                    "+0%%+(Lv^2)*100%%")),
            DEXTERITY = create(ID.DEXTERITY, Target.LEG_ARMOR, 1, 16, Slots.LEGS),
            OVERLOAD = create(ID.OVERLOAD, Target.ANY, 5, 32, Slots.ANY),
            EXPANSE = create(ID.EXPANSE, Target.ANY, 2, 16, Slots.ANY),
            REACTIVE_ARMOR = create(ID.REACTIVE_ARMOR, Target.CHEST_ARMOR, 1, 16, Slots.CHEST),
            MYSTIC_REMNANTS = create(ID.MYSTIC_REMNANTS, Target.WEAPON, 3, 16, Slots.MAINHAND),
            CURSE_OF_IGNORANCE = createCurse(ID.CURSE_OF_IGNORANCE, Target.ANY, 8, Slots.ANY, true),
            CURSE_OF_ENCHANTMENT = createCurse(ID.CURSE_OF_ENCHANTMENT, Target.ANY, 8, Slots.ANY, true),
            DISTORTION = create(ID.DISTORTION, Target.WEAPON, 3, 16, Slots.HAND),
            OVER_MENDING = create(ID.OVER_MENDING, Target.DURABILITY, 5, 16, Slots.ANY),
            ALMIGHTY = create(ID.ALMIGHTY, Target.MINING_TOOL, 4, 16, Slots.MAINHAND),
            CURSE_OF_INTANGIBILITY = createCurse(ID.CURSE_OF_INTANGIBILITY, Target.FOOT_ARMOR, 32, Slots.FEET, false),
            REPRISAL = create(ID.REPRISAL, Target.WEAPON, 3, 32, Slots.MAINHAND),
            RENOWN = create(ID.RENOWN, Target.HEAD_ARMOR, 3, 16, Slots.HEAD),
            ENGINEERING = create(ID.ENGINEERING, Target.MINING_TOOL, 1, 16, Slots.MAINHAND),
            ELECTRIFICATION = create(ID.ELECTRIFICATION, Target.TOOL_WEAPON_ARMOR, 3, 32, Slots.ANY);

    private static ResourceKey<Enchantment> create(
            String name, Target target, int maxLevel, int anvilCost, Slots slots, AttributeEffect... effects) {
        return create(name, new Definition(target, maxLevel, anvilCost, slots, false, false, List.of(effects)));
    }

    private static ResourceKey<Enchantment> createCurse(
            String name, Target target, int anvilCost, Slots slots, boolean onRandomLoot) {
        return create(name, new Definition(target, 1, anvilCost, slots, true, onRandomLoot, List.of()));
    }

    private static ResourceKey<Enchantment> create(String name, Definition definition) {
        var key = ResourceKey.create(Registries.ENCHANTMENT, ModUtils.loc(name));
        LIST.put(key, definition);
        return key;
    }
}
