package net.scratch221171.astralenchant.datagen.tag;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.Identifier;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AETags;
import org.jspecify.annotations.NonNull;

public class AEEntityTypeTagsProvider extends EntityTypeTagsProvider {
    // 銃の弾など、手に持った武器から撃ち出されるもの。無いmodの分は無視される
    private static final List<String> WEAPON_PROJECTILES = List.of(
            "immersiveengineering:railgun_shot",
            "immersiveengineering:revolver_shot",
            "immersiveengineering:revolver_shot_homing",
            "immersiveengineering:revolver_shot_wolfpack",
            "immersiveengineering:sawblade",
            "mekanism:flame",
            "tacz:bullet",
            "tconstruct:thrown_shuriken");

    public AEEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Constants.MODID);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider provider) {
        var tag = getOrCreateRawBuilder(AETags.Entities.WEAPON_PROJECTILES);
        WEAPON_PROJECTILES.forEach(id -> tag.addOptionalElement(Identifier.parse(id)));
    }
}
