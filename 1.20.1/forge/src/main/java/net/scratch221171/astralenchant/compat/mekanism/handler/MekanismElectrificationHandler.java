package net.scratch221171.astralenchant.compat.mekanism.handler;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.energy.IEnergyConversion;
import mekanism.api.energy.IEnergyConversionHelper;
import mekanism.api.energy.IMekanismStrictEnergyHandler;
import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.api.math.FloatingLong;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.util.LazyOptional;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;

public class MekanismElectrificationHandler {
    private static final Capability<IStrictEnergyHandler> STRICT_ENERGY =
            CapabilityManager.get(new CapabilityToken<>() {});

    /** Mekanismは、自分の道具をFEではなく独自の窓口から充電する */
    public static LazyOptional<?> wrap(Capability<?> capability, ItemStack stack, LazyOptional<?> original) {
        return capability == STRICT_ENERGY
                        && original.orElse(null) instanceof IMekanismStrictEnergyHandler base
                        && ElectrificationHandler.getLevel(stack) > 0
                        && conversion().isEnabled()
                ? LazyOptional.of(() -> new ElectrifiedEnergyHandler(stack, base))
                : original;
    }

    public static boolean consumeBattery(ItemStack stack, long energy, boolean simulate) {
        if (!conversion().isEnabled()
                || !(stack.getCapability(STRICT_ENERGY).orElse(null) instanceof IMekanismStrictEnergyHandler handler))
            return false;
        IEnergyContainer battery = handler.getEnergyContainer(0, null);
        FloatingLong joules = conversion().convertFrom(energy);
        // Mekanismの道具が自分の電池を使うときと同じ取り出し方
        if (battery == null
                || battery.extract(joules, Action.SIMULATE, AutomationType.MANUAL)
                        .smallerThan(joules)) return false;
        if (!simulate) battery.extract(joules, Action.EXECUTE, AutomationType.MANUAL);
        return true;
    }

    static IEnergyConversion conversion() {
        return IEnergyConversionHelper.INSTANCE.feConversion();
    }
}
