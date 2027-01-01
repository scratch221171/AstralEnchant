package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ProjectileWeaponItem.class)
public class ProjectileWeaponItemMixin {
    /** ロケット花火は、どの武器から撃たれたかを覚えていない */
    @WrapMethod(method = "shoot")
    private void astralenchant$rememberWeapon(
            ServerLevel level,
            LivingEntity shooter,
            InteractionHand hand,
            ItemStack weapon,
            List<ItemStack> projectiles,
            float velocity,
            float inaccuracy,
            boolean isCrit,
            @Nullable LivingEntity target,
            Operation<Void> original) {
        ElectrificationHandler.startShooting(weapon);
        try {
            original.call(level, shooter, hand, weapon, projectiles, velocity, inaccuracy, isCrit, target);
        } finally {
            ElectrificationHandler.stopShooting();
        }
    }
}
