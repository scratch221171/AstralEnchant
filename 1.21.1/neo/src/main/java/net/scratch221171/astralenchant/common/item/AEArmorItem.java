package net.scratch221171.astralenchant.common.item;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.scratch221171.astralenchant.common.component.DisabledEnchantments;
import net.scratch221171.astralenchant.common.registry.AEDataComponents;
import org.jspecify.annotations.Nullable;

public class AEArmorItem extends ArmorItem implements IAEDescribable {
    @Nullable private final String descKey;

    @Nullable private final Style style;

    public AEArmorItem(
            Holder<ArmorMaterial> material,
            Type type,
            Properties properties,
            @Nullable String descKey,
            @Nullable Style style) {
        super(material, type, properties);
        this.descKey = descKey;
        this.style = style;
    }

    @Override
    public String getDescKey(ItemStack stack) {
        return descKey;
    }

    @Override
    public Style getDescStyle(ItemStack stack) {
        return style;
    }

    /** ワークベンチで無効にしていたものは、無効のまま本に移す */
    public static void dropBookOnBreak(ItemStack stack, Entity entity) {
        if (entity == null) return;
        var enchantments = stack.getTagEnchantments();
        var disabled = stack.getOrDefault(AEDataComponents.DISABLED_ENCHANTMENTS, DisabledEnchantments.EMPTY);
        if (enchantments.isEmpty() && disabled.isEmpty()) return;
        var book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantmentHelper.setEnchantments(book, enchantments);
        if (!disabled.isEmpty()) book.set(AEDataComponents.DISABLED_ENCHANTMENTS, disabled);
        if (entity instanceof Player player) {
            player.getInventory().placeItemBackInInventory(book);
        } else {
            entity.spawnAtLocation(book);
        }
    }
}
