package net.scratch221171.astralenchant.common.registry;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ToolMaterial;
import net.scratch221171.astralenchant.common.init.AETags;

public class AEToolMaterials {

    /** 採掘速度は、鉄(6)よりわずかに速い */
    public static final ToolMaterial ARCANIUM = new ToolMaterial(
            BlockTags.INCORRECT_FOR_IRON_TOOL,
            ToolMaterial.IRON.durability(),
            7,
            ToolMaterial.IRON.attackDamageBonus(),
            50,
            AETags.Items.INGOTS_ARCANIUM);
}
