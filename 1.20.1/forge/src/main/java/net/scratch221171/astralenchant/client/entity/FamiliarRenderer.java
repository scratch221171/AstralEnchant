package net.scratch221171.astralenchant.client.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.VexRenderer;
import net.minecraft.world.entity.monster.Vex;
import org.jetbrains.annotations.NotNull;

public class FamiliarRenderer extends VexRenderer {
    public FamiliarRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected boolean shouldShowName(@NotNull Vex familiar) {
        return false;
    }
}
