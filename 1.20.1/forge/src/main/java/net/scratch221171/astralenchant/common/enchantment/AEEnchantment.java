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
import net.scratch221171.astralenchant.common.enchantment.handler.ElectrificationHandler;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import org.jetbrains.annotations.NotNull;

public class AEEnchantment extends Enchantment {
    private static final EnchantmentCategory ANY_ITEM = EnchantmentCategory.create("ASTRALENCHANT_ANY", item -> true);
    private static final EnchantmentCategory TOOL_WEAPON_ARMOR = EnchantmentCategory.create(
            "ASTRALENCHANT_TOOL_WEAPON_ARMOR",
            item -> EnchantmentCategory.DIGGER.canEnchant(item)
                    || EnchantmentCategory.WEAPON.canEnchant(item)
                    || EnchantmentCategory.BOW.canEnchant(item)
                    || EnchantmentCategory.CROSSBOW.canEnchant(item)
                    || EnchantmentCategory.TRIDENT.canEnchant(item)
                    || EnchantmentCategory.ARMOR.canEnchant(item));

    private final ResourceKey<Enchantment> key;
    private final AEEnchantments.Definition definition;
    private final EquipmentSlot[] slots;

    public AEEnchantment(ResourceKey<Enchantment> key, AEEnchantments.Definition definition) {
        // AnvilMenuMixinのコスト計算がVERY_RAREを前提にしているので、変えないこと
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
            case HEAD_ARMOR -> EnchantmentCategory.ARMOR_HEAD;
            case CHEST_ARMOR -> EnchantmentCategory.ARMOR_CHEST;
            case LEG_ARMOR -> EnchantmentCategory.ARMOR_LEGS;
            case FOOT_ARMOR -> EnchantmentCategory.ARMOR_FEET;
            case TOOL_WEAPON_ARMOR -> TOOL_WEAPON_ARMOR;
        };
    }

    public ResourceKey<Enchantment> key() {
        return key;
    }

    public AEEnchantments.Definition definition() {
        return definition;
    }

    /** 毎tick使うので配列をそのまま返す(書き換えないこと) */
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
        // エンチャントを一切受け付けないアイテムにも付けられるようにする
        if (key == AEEnchantments.AFFINITY) return true;
        // 1.20.1のWEAPONは剣だけなので、1.21と同じく斧にも付けられるようにする
        if (definition.target() == AEEnchantments.Target.WEAPON && stack.getItem() instanceof AxeItem) return true;
        if (key == AEEnchantments.ELECTRIFICATION && ElectrificationHandler.isElectricGear(stack)) return true;
        return super.canEnchant(stack);
    }

    @Override
    public boolean allowedInCreativeTab(Item book, Set<EnchantmentCategory> allowedCategories) {
        return EnchantmentToggles.isEnabled(key) && super.allowedInCreativeTab(book, allowedCategories);
    }
}
