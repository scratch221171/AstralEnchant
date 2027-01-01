package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.compat.mekanism.MekanismCompat;
import net.scratch221171.astralenchant.compat.mekanism.handler.MekanismElectrificationHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 窓口を登録すると、他のmodが登録したものとの優先順位が決まらず、本来の電池と合わせられない */
@Mixin(ItemCapability.class)
public class ItemCapabilityMixin {
    @ModifyReturnValue(method = "getCapability", at = @At("RETURN"))
    private Object astralenchant$addStoredEnergy(Object original, ItemStack stack, Object context) {
        if ((Object) this != Capabilities.EnergyStorage.ITEM) {
            return MekanismCompat.isLoaded() ? MekanismElectrificationHandler.wrap(this, stack, original) : original;
        }
        return ElectrificationHandler.wrap(stack, (IEnergyStorage) original);
    }
}
