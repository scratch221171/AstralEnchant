package net.scratch221171.astralenchant.common.item;

import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jspecify.annotations.Nullable;

/** 防具としての性質(耐久値・装備スロット・属性)はすべて{@link Item.Properties}側で設定する */
public class AEArmorItem extends Item implements IAEDescribable {

    @Nullable private final String descKey;

    @Nullable private final Style style;

    public AEArmorItem(Properties properties, @Nullable String descKey, @Nullable Style style) {
        super(properties);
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

    public static void dropBookOnBreak(ItemStack stack, Entity entity) {
        if (!EnchantmentHelper.hasAnyEnchantments(stack) || entity == null) return;
        var book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantmentHelper.setEnchantments(book, stack.getTagEnchantments());
        if (entity instanceof Player player) {
            player.getInventory().placeItemBackInInventory(book);
        } else if (entity.level() instanceof ServerLevel level) {
            entity.spawnAtLocation(level, book);
        }
    }
}
