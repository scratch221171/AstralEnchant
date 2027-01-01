package net.scratch221171.astralenchant.compat.mekanism.handler;

import java.util.List;
import mekanism.api.Action;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.energy.IEnergyConversion;
import mekanism.api.energy.IMekanismStrictEnergyHandler;
import mekanism.api.math.FloatingLong;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import org.jetbrains.annotations.Nullable;

/** 本来の電池に入りきらなかった分を、通電の分に入れる。Mekanismの道具が使うのは、本来の電池だけ */
record ElectrifiedEnergyHandler(ItemStack stack, IMekanismStrictEnergyHandler base)
        implements IMekanismStrictEnergyHandler {
    @Override
    public List<IEnergyContainer> getEnergyContainers(@Nullable Direction side) {
        return base.getEnergyContainers(side);
    }

    @Override
    public void onContentsChanged() {
        base.onContentsChanged();
    }

    @Override
    public FloatingLong insertEnergy(FloatingLong amount, Action action) {
        return insertEnergy(amount, getEnergySideFor(), action);
    }

    @Override
    public FloatingLong insertEnergy(FloatingLong amount, @Nullable Direction side, Action action) {
        FloatingLong needed = FloatingLong.ZERO;
        for (IEnergyContainer container : getEnergyContainers(side)) needed = needed.add(container.getNeeded());
        FloatingLong remainder = base.insertEnergy(amount, side, action);
        // 1回に入る量の上限で残った分は、次の充電に回す
        if (remainder.isZero() || amount.subtract(remainder).smallerThan(needed)) return remainder;
        return remainder.subtract(insertExtra(remainder, action));
    }

    private FloatingLong insertExtra(FloatingLong joules, Action action) {
        IEnergyConversion conversion = MekanismElectrificationHandler.conversion();
        int capacity = ElectrificationHandler.getCapacity(ElectrificationHandler.getLevel(stack));
        int stored = ElectrificationHandler.getStoredEnergy(stack, capacity);
        int energy = Math.min(capacity - stored, conversion.convertToAsInt(joules));
        while (energy > 0 && conversion.convertFrom(energy).greaterThan(joules)) energy--;
        if (energy <= 0) return FloatingLong.ZERO;
        if (action.execute()) ElectrificationHandler.setStoredEnergy(stack, stored + energy);
        return conversion.convertFrom(energy);
    }
}
