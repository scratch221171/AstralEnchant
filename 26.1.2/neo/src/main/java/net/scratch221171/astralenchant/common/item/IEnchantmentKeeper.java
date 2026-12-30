package net.scratch221171.astralenchant.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.common.component.DisabledEnchantments;
import net.scratch221171.astralenchant.common.registry.AEDataComponents;
import org.jspecify.annotations.Nullable;

/** 壊れると、付いていたエンチャントが本として残るアイテム */
public interface IEnchantmentKeeper extends IAEDescribable {
    String DESC_KEY = "armorMaterial." + Constants.MODID + ".arcanium.desc";

    @Override
    default String getDescKey(ItemStack stack) {
        return DESC_KEY;
    }

    @Override
    default Style getDescStyle(ItemStack stack) {
        return Style.EMPTY.withColor(ChatFormatting.GRAY);
    }

    /** ワークベンチで無効にしていたものは、無効のまま本に移す */
    static void dropBookOnBreak(ItemStack stack, @Nullable Entity entity) {
        if (entity == null) return;
        var enchantments = stack.getTagEnchantments();
        var disabled = stack.getOrDefault(AEDataComponents.DISABLED_ENCHANTMENTS, DisabledEnchantments.EMPTY);
        if (enchantments.isEmpty() && disabled.isEmpty()) return;
        var book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantmentHelper.setEnchantments(book, enchantments);
        if (!disabled.isEmpty()) book.set(AEDataComponents.DISABLED_ENCHANTMENTS, disabled);
        if (entity instanceof Player player) {
            player.getInventory().placeItemBackInInventory(book);
        } else if (entity.level() instanceof ServerLevel level) {
            entity.spawnAtLocation(level, book);
        }
    }
}
