package net.scratch221171.astralenchant.datagen.recipe;

import com.simibubi.create.api.data.recipe.MixingRecipeGen;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.FluidTags;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.registry.AEItems;

public class AEMixingRecipeGen extends MixingRecipeGen {
    public AEMixingRecipeGen(PackOutput output) {
        super(output, Constants.MODID);
    }

    GeneratedRecipe LAVAPROOF_ARCANE_QUARTZ = create(ID.LAVAPROOF_ARCANE_QUARTZ, b -> b.whenModLoaded("create")
            .duration(250)
            .require(AEItems.LAVAPROOF_ARCANE_QUARTZ.get())
            .require(FluidTags.LAVA, 250)
            .output(AEItems.LUMINITE.get()));
}
