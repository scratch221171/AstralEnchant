package net.scratch221171.astralenchant.mixin;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Projectile.class)
public interface IProjectileInvoker {
    @Invoker("onHit")
    void astralenchant$onHit(HitResult result);
}
