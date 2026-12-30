package net.scratch221171.astralenchant.common.registry;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

public class AETiers {

    /** 採掘速度は、鉄(6)よりわずかに速い */
    public static final Tier ARCANIUM = new SimpleTier(
            BlockTags.INCORRECT_FOR_IRON_TOOL,
            Tiers.IRON.getUses(),
            7,
            Tiers.IRON.getAttackDamageBonus(),
            50,
            () -> Ingredient.of(AEItems.ARCANIUM_INGOT));
}
