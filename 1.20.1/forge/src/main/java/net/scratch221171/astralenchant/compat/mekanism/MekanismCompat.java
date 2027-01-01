package net.scratch221171.astralenchant.compat.mekanism;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.scratch221171.astralenchant.compat.mekanism.handler.MekanismElectrificationHandler;

/** Mekanismが無くても読み込まれるので、Mekanismのクラスには触れない */
public class MekanismCompat {
    private static final boolean LOADED = ModList.get().isLoaded("mekanism");

    public static boolean isLoaded() {
        return LOADED;
    }

    /** Mekanismの道具は、本来の電池の電力をFEとしては取り出させない */
    public static boolean consumeBattery(ItemStack stack, long energy, boolean simulate) {
        return LOADED && MekanismElectrificationHandler.consumeBattery(stack, energy, simulate);
    }
}
