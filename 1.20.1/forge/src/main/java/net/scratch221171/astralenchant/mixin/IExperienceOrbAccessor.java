package net.scratch221171.astralenchant.mixin;

import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ExperienceOrb.class)
public interface IExperienceOrbAccessor {
    @Invoker("repairPlayerItems")
    int astralenchant$repairPlayerItems(Player player, int value);
}
