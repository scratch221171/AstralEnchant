package net.scratch221171.astralenchant.common.energy;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.compat.mekanism.MekanismCompat;
import org.jspecify.annotations.Nullable;

/**
 * 通電でためられる電力。もともと電力をためられるアイテムでは、本来の電池に上乗せする
 *
 * @param base アイテム本来の電池
 */
public record ElectrificationEnergyStorage(
        ItemStack stack, @Nullable IEnergyStorage base) implements IEnergyStorage {
    /** 1回に出し入れできる量に上限のある電池のため */
    private static final int MAX_TRANSFERS = 100;

    private int getExtraCapacity() {
        return ElectrificationHandler.getCapacity(ElectrificationHandler.getLevel(stack));
    }

    private int getExtra() {
        return ElectrificationHandler.getStoredEnergy(stack, getExtraCapacity());
    }

    /** 本来の電池に入りきらなかった分だけを上乗せ分に入れる */
    @Override
    public int receiveEnergy(int amount, boolean simulate) {
        if (amount <= 0 || !canReceive()) return 0;
        int received = 0;
        if (base != null) {
            int before = base.getEnergyStored();
            received = base.receiveEnergy(amount, simulate);
            if (!isFull(base, before, received)) return received;
        }
        int extra = getExtra();
        int overflow = Math.min(getExtraCapacity() - extra, amount - received);
        if (overflow <= 0) return received;
        if (!simulate) ElectrificationHandler.setStoredEnergy(stack, extra + overflow);
        return received + overflow;
    }

    /** 独自の単位を使うmodの電池は、換算の端数のせいで、満タンでも残量が容量に届かないことがある */
    private static boolean isFull(IEnergyStorage base, int before, int received) {
        return (long) before + received >= base.getMaxEnergyStored() - 1L
                || received == 0 && before > 0 && base.receiveEnergy(Integer.MAX_VALUE, true) == 0;
    }

    /** 上乗せ分は外に出さない */
    @Override
    public int extractEnergy(int amount, boolean simulate) {
        return base == null ? 0 : base.extractEnergy(amount, simulate);
    }

    @Override
    public int getEnergyStored() {
        return add(base == null ? 0 : base.getEnergyStored(), getExtra());
    }

    @Override
    public int getMaxEnergyStored() {
        return add(base == null ? 0 : base.getMaxEnergyStored(), getExtraCapacity());
    }

    private static int add(int a, int b) {
        return (int) Math.min((long) a + b, Integer.MAX_VALUE);
    }

    @Override
    public boolean canExtract() {
        return base != null && base.canExtract();
    }

    @Override
    public boolean canReceive() {
        return base == null || base.canReceive();
    }

    /** 上乗せ分から先に使う。足りないときは何も得られないが、半端に残って止まらないよう、上乗せ分だけのときは0にする */
    public boolean consume(long cost, boolean simulate) {
        int extra = getExtra();
        if (cost <= extra) {
            if (!simulate) ElectrificationHandler.setStoredEnergy(stack, extra - (int) cost);
            return true;
        }
        if (base == null) {
            if (!simulate) ElectrificationHandler.setStoredEnergy(stack, 0);
            return false;
        }
        long shortage = cost - extra;
        boolean extractable = canExtract(shortage);
        if (!extractable && !MekanismCompat.consumeBattery(stack, shortage, simulate)) return false;
        if (simulate) return true;
        ElectrificationHandler.setStoredEnergy(stack, 0);
        if (!extractable) return true;
        for (int i = 0; i < MAX_TRANSFERS && shortage > 0; i++) {
            int extracted = base.extractEnergy((int) shortage, false);
            if (extracted <= 0) break;
            shortage -= extracted;
        }
        return shortage <= 0;
    }

    private boolean canExtract(long energy) {
        return base.canExtract()
                && base.getEnergyStored() >= energy
                && (long) base.extractEnergy((int) energy, true) * MAX_TRANSFERS >= energy;
    }

    /** 自分の電池を直接減らすmodが多いので、減った分を上乗せ分から移す */
    public void refillBase() {
        if (base == null || !base.canReceive()) return;
        int extra = getExtra();
        int remaining = extra;
        for (int i = 0; i < MAX_TRANSFERS && remaining > 0; i++) {
            int moved = base.receiveEnergy(remaining, false);
            if (moved <= 0) break;
            remaining -= moved;
        }
        if (remaining != extra) ElectrificationHandler.setStoredEnergy(stack, remaining);
    }
}
