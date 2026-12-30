package net.scratch221171.astralenchant.common.item;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.scratch221171.astralenchant.common.registry.AETiers;

/** 攻撃力と攻撃速度は、剣の攻撃速度(鉄は-2.4)を除いて鉄と同じ */
public final class ArcaniumTools {
    private ArcaniumTools() {}

    public static class Sword extends SwordItem implements IEnchantmentKeeper {
        public Sword(Properties properties) {
            super(AETiers.ARCANIUM, 3, -2.2F, properties);
        }
    }

    public static class Pickaxe extends PickaxeItem implements IEnchantmentKeeper {
        public Pickaxe(Properties properties) {
            super(AETiers.ARCANIUM, 1, -2.8F, properties);
        }
    }

    public static class Axe extends AxeItem implements IEnchantmentKeeper {
        public Axe(Properties properties) {
            super(AETiers.ARCANIUM, 6, -3.1F, properties);
        }
    }

    public static class Shovel extends ShovelItem implements IEnchantmentKeeper {
        public Shovel(Properties properties) {
            super(AETiers.ARCANIUM, 1.5F, -3, properties);
        }
    }

    public static class Hoe extends HoeItem implements IEnchantmentKeeper {
        public Hoe(Properties properties) {
            super(AETiers.ARCANIUM, -2, -1, properties);
        }
    }
}
