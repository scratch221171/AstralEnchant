package net.scratch221171.astralenchant.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 窓口を登録すると、他のmodが登録したものとの優先順位が決まらず、本来の電池と合わせられない */
@Mixin(ItemCapability.class)
public class ItemCapabilityMixin {
    @ModifyReturnValue(method = "getCapability", at = @At("RETURN"))
    private Object astralenchant$addStoredEnergy(Object original, ItemStack stack, Object context) {
        if ((Object) this != Capabilities.Energy.ITEM) return original;
        return ElectrificationHandler.wrap(stack, (ItemAccess) context, (EnergyHandler) original);
    }
}
