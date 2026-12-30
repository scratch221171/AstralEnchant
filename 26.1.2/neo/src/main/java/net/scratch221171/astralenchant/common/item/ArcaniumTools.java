package net.scratch221171.astralenchant.common.item;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;
import net.scratch221171.astralenchant.common.registry.AEToolMaterials;

/** 攻撃力と攻撃速度は、剣の攻撃速度(鉄は-2.4)を除いて鉄と同じ */
public final class ArcaniumTools {
    private ArcaniumTools() {}

    public static class Sword extends Item implements IEnchantmentKeeper {
        public Sword(Properties properties) {
            super(properties.sword(AEToolMaterials.ARCANIUM, 3, -2.2F));
        }
    }

    public static class Pickaxe extends Item implements IEnchantmentKeeper {
        public Pickaxe(Properties properties) {
            super(properties.pickaxe(AEToolMaterials.ARCANIUM, 1, -2.8F));
        }
    }

    public static class Axe extends AxeItem implements IEnchantmentKeeper {
        public Axe(Properties properties) {
            super(AEToolMaterials.ARCANIUM, 6, -3.1F, properties);
        }
    }

    public static class Shovel extends ShovelItem implements IEnchantmentKeeper {
        public Shovel(Properties properties) {
            super(AEToolMaterials.ARCANIUM, 1.5F, -3, properties);
        }
    }

    public static class Hoe extends HoeItem implements IEnchantmentKeeper {
        public Hoe(Properties properties) {
            super(AEToolMaterials.ARCANIUM, -2, -1, properties);
        }
    }
}
