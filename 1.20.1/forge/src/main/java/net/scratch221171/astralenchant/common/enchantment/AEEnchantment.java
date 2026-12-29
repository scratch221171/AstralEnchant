package net.scratch221171.astralenchant.common.enchantment;

import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.jetbrains.annotations.NotNull;

/** このmodのエンチャントの実体。違いはすべて{@link AEEnchantments.Definition}に書かれている。 */
public class AEEnchantment extends Enchantment {
    private static final EnchantmentCategory ANY_ITEM = EnchantmentCategory.create("ASTRALENCHANT_ANY", item -> true);

    private final ResourceKey<Enchantment> key;
    private final AEEnchantments.Definition definition;
    private final EquipmentSlot[] slots;

    public AEEnchantment(ResourceKey<Enchantment> key, AEEnchantments.Definition definition) {
        // 金床のコストはAnvilMenuMixinでDefinition#anvilCostに合わせる。VERY_RAREが前提なので変えないこと
        super(
                Rarity.VERY_RARE,
                category(definition.target()),
                definition.slots().slots());
        this.key = key;
        this.definition = definition;
        this.slots = definition.slots().slots();
    }

    private static EnchantmentCategory category(AEEnchantments.Target target) {
        return switch (target) {
            case ANY -> ANY_ITEM;
            case WEAPON -> EnchantmentCategory.WEAPON;
            case MINING_TOOL -> EnchantmentCategory.DIGGER;
            case DURABILITY -> EnchantmentCategory.BREAKABLE;
            case ARMOR -> EnchantmentCategory.ARMOR;
            case CHEST_ARMOR -> EnchantmentCategory.ARMOR_CHEST;
            case LEG_ARMOR -> EnchantmentCategory.ARMOR_LEGS;
            case FOOT_ARMOR -> EnchantmentCategory.ARMOR_FEET;
        };
    }

    public ResourceKey<Enchantment> key() {
        return key;
    }

    public AEEnchantments.Definition definition() {
        return definition;
    }

    /** 効果が発揮されるスロット。毎tick使うので配列をそのまま返す(書き換えないこと) */
    public EquipmentSlot[] activeSlots() {
        return slots;
    }

    @Override
    public int getMinCost(int level) {
        return definition.minCost(level);
    }

    @Override
    public int getMaxCost(int level) {
        return definition.maxCost(level);
    }

    @Override
    public int getMaxLevel() {
        return definition.maxLevel();
    }

    @Override
    public boolean isCurse() {
        return definition.curse();
    }

    // エンチャントテーブルや村人からは手に入らない
    @Override
    public boolean isTreasureOnly() {
        return true;
    }

    @Override
    public boolean isTradeable() {
        return false;
    }

    @Override
    public boolean isDiscoverable() {
        return definition.onRandomLoot() && EnchantmentToggles.isEnabled(key);
    }

    @Override
    public boolean canEnchant(@NotNull ItemStack stack) {
        if (!EnchantmentToggles.isEnabled(key)) return false;
        // エンチャントを一切受け付けないアイテムにも、親和だけは付けられるようにする
        if (key == AEEnchantments.AFFINITY) return true;
        // 1.20.1のWEAPONは剣だけなので、1.21と同じく斧にも付けられるようにする
        if (definition.target() == AEEnchantments.Target.WEAPON && stack.getItem() instanceof AxeItem) return true;
        return super.canEnchant(stack);
    }

    @Override
    public boolean allowedInCreativeTab(Item book, Set<EnchantmentCategory> allowedCategories) {
        return EnchantmentToggles.isEnabled(key) && super.allowedInCreativeTab(book, allowedCategories);
    }
}
