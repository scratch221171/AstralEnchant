package net.scratch221171.astralenchant.mixin.compat.client.appleskin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import squeek.appleskin.client.HUDOverlayHandler;

@Pseudo
@Mixin(value = HUDOverlayHandler.class, remap = false)
public interface HUDOverlayHandlerAccessor {
    @Accessor("flashAlpha")
    static float getAlpha() {
        throw new AssertionError();
    }
}
