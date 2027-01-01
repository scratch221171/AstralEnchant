package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityProvider;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.compat.mekanism.MekanismCompat;
import net.scratch221171.astralenchant.compat.mekanism.handler.MekanismElectrificationHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 後付けの窓口は、アイテム本来のものがあると使われず、本来の電池と合わせられない */
@Mixin(value = CapabilityProvider.class, remap = false)
public class CapabilityProviderMixin {
    @ModifyReturnValue(method = "getCapability", at = @At("RETURN"))
    private LazyOptional<?> astralenchant$addStoredEnergy(
            LazyOptional<?> original, Capability<?> capability, Direction side) {
        if (!((Object) this instanceof ItemStack stack)) return original;
        if (capability != ForgeCapabilities.ENERGY) {
            return MekanismCompat.isLoaded()
                    ? MekanismElectrificationHandler.wrap(capability, stack, original)
                    : original;
        }
        return ElectrificationHandler.wrap(stack, original.cast());
    }
}
