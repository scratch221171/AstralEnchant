package net.scratch221171.astralenchant.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface ILivingEntityAccessor {
    @Accessor("lastHurt")
    float astralenchant$getLastHurt();

    @Accessor("lastHurt")
    void astralenchant$setLastHurt(float lastHurt);

    @Accessor("attackStrengthTicker")
    int astralenchant$getAttackStrengthTicker();

    @Accessor("attackStrengthTicker")
    void astralenchant$setAttackStrengthTicker(int ticks);
}
