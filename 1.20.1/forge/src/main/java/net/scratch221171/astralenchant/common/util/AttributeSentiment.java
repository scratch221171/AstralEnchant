package net.scratch221171.astralenchant.common.util;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.common.ForgeMod;
import net.scratch221171.astralenchant.common.registry.AEAttributes;

/** 属性の値が増えることが、持ち主にとって良いことかどうか。1.21以降のAttribute.Sentimentに相当する。 */
public enum AttributeSentiment {
    POSITIVE,
    NEUTRAL,
    NEGATIVE;

    public static AttributeSentiment of(Attribute attribute) {
        if (attribute == AEAttributes.COOLDOWN_DURATION.get()) return NEGATIVE;
        if (attribute == ForgeMod.ENTITY_GRAVITY.get() || attribute == ForgeMod.NAMETAG_DISTANCE.get()) return NEUTRAL;
        return POSITIVE;
    }
}
