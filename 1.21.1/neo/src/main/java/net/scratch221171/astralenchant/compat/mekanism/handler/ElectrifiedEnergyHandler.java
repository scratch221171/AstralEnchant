package net.scratch221171.astralenchant.compat.mekanism.handler;

import java.util.List;
import mekanism.api.Action;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.energy.IMekanismStrictEnergyHandler;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import org.jspecify.annotations.Nullable;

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
    public long insertEnergy(long amount, Action action) {
        return insertEnergy(amount, getEnergySideFor(), action);
    }

    @Override
    public long insertEnergy(long amount, @Nullable Direction side, Action action) {
        long needed = 0;
        for (IEnergyContainer container : getEnergyContainers(side)) needed += container.getNeeded();
        long remainder = base.insertEnergy(amount, side, action);
        // 1回に入る量の上限で残った分は、次の充電に回す
        if (remainder <= 0 || amount - remainder < needed) return remainder;
        return remainder - insertExtra(remainder, action);
    }

    private long insertExtra(long joules, Action action) {
        int capacity = ElectrificationHandler.getCapacity(ElectrificationHandler.getLevel(stack));
        int stored = ElectrificationHandler.getStoredEnergy(stack, capacity);
        long energy = Math.min(
                capacity - stored, MekanismElectrificationHandler.conversion().convertTo(joules));
        while (energy > 0 && MekanismElectrificationHandler.toJoules(energy) > joules) energy--;
        if (energy <= 0) return 0;
        if (action.execute()) ElectrificationHandler.setStoredEnergy(stack, stored + (int) energy);
        return MekanismElectrificationHandler.toJoules(energy);
    }
}
