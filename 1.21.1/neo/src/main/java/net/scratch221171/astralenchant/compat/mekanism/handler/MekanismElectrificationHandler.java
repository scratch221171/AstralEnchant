package net.scratch221171.astralenchant.compat.mekanism.handler;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.energy.IEnergyConversion;
import mekanism.api.energy.IEnergyConversionHelper;
import mekanism.api.energy.IMekanismStrictEnergyHandler;
import mekanism.api.energy.IStrictEnergyHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import org.jspecify.annotations.Nullable;

public class MekanismElectrificationHandler {
    private static final ItemCapability<IStrictEnergyHandler, @Nullable Void> STRICT_ENERGY = ItemCapability.createVoid(
            ResourceLocation.fromNamespaceAndPath("mekanism", "strict_energy_handler"), IStrictEnergyHandler.class);

    /** Mekanismは、自分の道具をFEではなく独自の窓口から充電する */
    public static @Nullable Object wrap(Object capability, ItemStack stack, @Nullable Object original) {
        return capability == STRICT_ENERGY
                        && original instanceof IMekanismStrictEnergyHandler base
                        && ElectrificationHandler.getLevel(stack) > 0
                        && conversion().isEnabled()
                ? new ElectrifiedEnergyHandler(stack, base)
                : original;
    }

    public static boolean consumeBattery(ItemStack stack, long energy, boolean simulate) {
        if (!conversion().isEnabled()
                || !(stack.getCapability(STRICT_ENERGY) instanceof IMekanismStrictEnergyHandler handler)) return false;
        IEnergyContainer battery = handler.getEnergyContainer(0, null);
        long joules = toJoules(energy);
        // Mekanismの道具が自分の電池を使うときと同じ取り出し方
        if (battery == null || battery.extract(joules, Action.SIMULATE, AutomationType.MANUAL) < joules) return false;
        if (!simulate) battery.extract(joules, Action.EXECUTE, AutomationType.MANUAL);
        return true;
    }

    static IEnergyConversion conversion() {
        return IEnergyConversionHelper.INSTANCE.feConversion();
    }

    /** 端数を切り捨てると、少ない電力で多くためられてしまう */
    static long toJoules(long energy) {
        return (long) Math.ceil(energy * conversion().getConversion());
    }
}
