package net.scratch221171.astralenchant.mixin.compat.epicfight;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "yesman.epicfight.api.animation.types.EntityState", remap = false)
public interface EntityStateAccessor {

    @Invoker("attacking")
    boolean astralenchant$attacking();
}
