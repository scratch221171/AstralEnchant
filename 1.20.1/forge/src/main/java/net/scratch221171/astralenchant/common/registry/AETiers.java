package net.scratch221171.astralenchant.common.registry;

import java.util.List;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;
import net.scratch221171.astralenchant.ModUtils;

public class AETiers {

    /** 採掘速度は、鉄(6)よりわずかに速い */
    public static final Tier ARCANIUM = TierSortingRegistry.registerTier(
            new ForgeTier(
                    Tiers.IRON.getLevel(),
                    Tiers.IRON.getUses(),
                    7,
                    Tiers.IRON.getAttackDamageBonus(),
                    50,
                    BlockTags.create(ModUtils.loc("needs_arcanium_tool")),
                    () -> Ingredient.of(AEItems.ARCANIUM_INGOT.get())),
            ModUtils.loc("arcanium"),
            List.of(Tiers.IRON),
            List.of(Tiers.DIAMOND));
}
