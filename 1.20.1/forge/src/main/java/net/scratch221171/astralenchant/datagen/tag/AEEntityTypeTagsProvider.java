package net.scratch221171.astralenchant.datagen.tag;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEEntityTypes;
import org.jetbrains.annotations.NotNull;

public class AEEntityTypeTagsProvider extends EntityTypeTagsProvider {
    /** L2Hostilityは、{@link net.minecraft.world.entity.monster.Enemy}をすべて強化する */
    private static final TagKey<EntityType<?>> L2HOSTILITY_BLACKLIST =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("l2hostility", "blacklist"));

    private static final List<String> WEAPON_PROJECTILES = List.of(
            "immersiveengineering:railgun_shot",
            "immersiveengineering:revolver_shot",
            "immersiveengineering:revolver_shot_homing",
            "immersiveengineering:revolver_shot_wolfpack",
            "immersiveengineering:sawblade",
            "mekanism:flame",
            "tacz:bullet",
            "tconstruct:thrown_shuriken");

    public AEEntityTypeTagsProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Constants.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        var tag = tag(AETags.Entities.WEAPON_PROJECTILES);
        WEAPON_PROJECTILES.forEach(id -> tag.addOptional(new ResourceLocation(id)));
        tag(L2HOSTILITY_BLACKLIST).add(AEEntityTypes.FAMILIAR.get());
    }
}
