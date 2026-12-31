package net.scratch221171.astralenchant.datagen.tag;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.init.AETags;
import net.scratch221171.astralenchant.common.registry.AEEntityTypes;
import org.jspecify.annotations.NonNull;

public class AEEntityTypeTagsProvider extends EntityTypeTagsProvider {
    /** L2Hostilityは、{@link net.minecraft.world.entity.monster.Enemy}をすべて強化する */
    private static final TagKey<EntityType<?>> L2HOSTILITY_BLACKLIST =
            TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("l2hostility", "blacklist"));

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
        getOrCreateRawBuilder(L2HOSTILITY_BLACKLIST).addElement(AEEntityTypes.FAMILIAR.getId());
    }
}
