package net.scratch221171.astralenchant.common.energy;

import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.common.registry.AEDataComponents;
import org.jspecify.annotations.Nullable;

/**
 * 通電でためられる電力。もともと電力をためられるアイテムでは、本来の電池に上乗せする
 *
 * @param base アイテム本来の電池
 */
public record ElectrificationEnergyHandler(
        ItemAccess access, @Nullable EnergyHandler base) implements EnergyHandler {
    /** 1回に出し入れできる量に上限のある電池のため */
    private static final int MAX_TRANSFERS = 100;

    private int getExtraCapacity() {
        if (access.getAmount() != 1) return 0;
        return ElectrificationHandler.getCapacity(
                ElectrificationHandler.getLevel(access.getResource().toStack()));
    }

    private int getExtra(int capacity) {
        return Math.min(access.getResource().getOrDefault(AEDataComponents.STORED_ENERGY.get(), 0), capacity);
    }

    private boolean setExtra(int energy, TransactionContext transaction) {
        var resource = access.getResource();
        var updated = energy > 0
                ? resource.with(AEDataComponents.STORED_ENERGY.get(), energy)
                : resource.without(AEDataComponents.STORED_ENERGY.get());
        return updated.equals(resource) || access.exchange(updated, 1, transaction) == 1;
    }

    @Override
    public long getAmountAsLong() {
        return (base == null ? 0 : base.getAmountAsLong()) + getExtra(getExtraCapacity());
    }

    @Override
    public long getCapacityAsLong() {
        return (base == null ? 0 : base.getCapacityAsLong()) + getExtraCapacity();
    }

    /** 本来の電池に入りきらなかった分だけを上乗せ分に入れる */
    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        int inserted = 0;
        if (base != null) {
            inserted = base.insert(amount, transaction);
            // 独自の単位を使うmodの電池は、換算の端数のせいで、満タンでも残量が容量に届かないことがある
            if (base.getAmountAsLong() < base.getCapacityAsLong() - 1) return inserted;
        }
        int capacity = getExtraCapacity();
        int extra = getExtra(capacity);
        int overflow = Math.min(capacity - extra, amount - inserted);
        return overflow > 0 && setExtra(extra + overflow, transaction) ? inserted + overflow : inserted;
    }

    /** 上乗せ分は外に出さない */
    @Override
    public int extract(int amount, TransactionContext transaction) {
        return base == null ? 0 : base.extract(amount, transaction);
    }

    /** 上乗せ分から先に使う。足りないときは何も得られないが、半端に残って止まらないよう、上乗せ分だけのときは0にする */
    public boolean consume(long cost, boolean simulate) {
        int extra = getExtra(getExtraCapacity());
        if (cost <= extra && simulate) return true;
        if (cost > extra && base == null && (simulate || extra == 0)) return false;
        try (var transaction = Transaction.openRoot()) {
            if (cost <= extra) {
                if (!setExtra(extra - (int) cost, transaction)) return false;
                transaction.commit();
                return true;
            }
            if (!setExtra(0, transaction)) return false;
            if (base == null) {
                transaction.commit();
                return false;
            }
            long shortage = cost - extra;
            for (int i = 0; i < MAX_TRANSFERS && shortage > 0; i++) {
                int extracted = base.extract((int) shortage, transaction);
                if (extracted <= 0) break;
                shortage -= extracted;
            }
            if (shortage > 0) return false;
            if (!simulate) transaction.commit();
            return true;
        }
    }

    /** 自分の電池を直接減らすmodが多いので、減った分を上乗せ分から移す */
    public void refillBase() {
        if (base == null) return;
        int extra = getExtra(getExtraCapacity());
        if (extra <= 0) return;
        try (var transaction = Transaction.openRoot()) {
            int remaining = extra;
            for (int i = 0; i < MAX_TRANSFERS && remaining > 0; i++) {
                int moved = base.insert(remaining, transaction);
                if (moved <= 0) break;
                remaining -= moved;
            }
            if (remaining != extra && setExtra(remaining, transaction)) transaction.commit();
        }
    }
}
