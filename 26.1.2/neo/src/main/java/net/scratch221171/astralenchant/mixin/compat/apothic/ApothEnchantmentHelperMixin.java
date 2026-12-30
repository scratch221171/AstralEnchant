package net.scratch221171.astralenchant.mixin.compat.apothic;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scratch221171.astralenchant.Constants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Apothic Enchantingのエンチャント台はエンチャントのコストを独自に決めるので、Astral Enchantのものが出ないよう候補から外す */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentHelper", remap = false)
public class ApothEnchantmentHelperMixin {

    @ModifyReturnValue(method = "getPossibleEnchantments", at = @At("RETURN"))
    private static Stream<Holder<Enchantment>> astralenchant$excludeFromTable(Stream<Holder<Enchantment>> candidates) {
        return candidates.filter(candidate -> candidate
                .unwrapKey()
                .filter(key -> key.identifier().getNamespace().equals(Constants.MODID))
                .isEmpty());
    }
}
