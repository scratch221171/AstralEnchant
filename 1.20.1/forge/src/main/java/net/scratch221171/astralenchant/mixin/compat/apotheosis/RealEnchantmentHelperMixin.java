package net.scratch221171.astralenchant.mixin.compat.apotheosis;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.scratch221171.astralenchant.common.enchantment.AEEnchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Apotheosisのエンチャント台はエンチャントのコストを独自に決めるので、Astral Enchantのものが出ないよう候補から外す */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.apotheosis.ench.table.RealEnchantmentHelper", remap = false)
public class RealEnchantmentHelperMixin {

    @ModifyReturnValue(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static List<EnchantmentInstance> astralenchant$excludeFromTable(List<EnchantmentInstance> candidates) {
        candidates.removeIf(candidate -> candidate.enchantment instanceof AEEnchantment);
        return candidates;
    }
}
