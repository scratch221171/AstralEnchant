package net.scratch221171.astralenchant.client.enchantment.handler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringDecomposer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.CommonUtil;

/** ツールチップにあるエンチャントの名前を、1文字ずつ色付けする */
final class EnchantmentNameColorizer {

    private EnchantmentNameColorizer() {}

    @FunctionalInterface
    interface LetterColor {
        /** @return 0xRRGGBB */
        int get(int index, int length);
    }

    static void colorize(ItemTooltipEvent event, ResourceKey<Enchantment> enchantment, LetterColor color) {
        ItemStack stack = event.getItemStack();
        if (AEUtil.getEnchantmentLevel(enchantment, stack) > 0
                || AEUtil.getEnchantmentLevel(
                                enchantment,
                                stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY))
                        > 0) {
            AEUtil.modifyTooltip(
                    event.getToolTip(),
                    c -> AEUtil.isTranslationOf(c, CommonUtil.getLangKey(enchantment)),
                    c -> colorize(c, color));
        }
    }

    private static Component colorize(Component component, LetterColor color) {
        List<MutableComponent> letters = splitLetters(component);
        var result = Component.empty();
        int length = letters.size();
        for (int i = 0; i < length; i++) {
            MutableComponent letter = letters.get(i);
            // リソースパックが色を決めた文字は、その色のままにする
            if (letter.getStyle().getColor() == null) {
                int rgb = color.get(i, length);
                letter.withStyle(style -> style.withColor(rgb));
            }
            result.append(letter);
        }
        return result;
    }

    /** charごとに分けると、色コードや、アイコンに使われる2つで1組の文字が途中で切れてしまう */
    private static List<MutableComponent> splitLetters(Component component) {
        List<MutableComponent> letters = new ArrayList<>();
        component.visit(
                (style, text) -> {
                    // 元の色を外しておけば、色が残るのは色コードで決められた文字だけになる
                    StringDecomposer.iterateFormatted(
                            text,
                            style.withColor((TextColor) null),
                            (index, letterStyle, codePoint) ->
                                    letters.add(Component.literal(Character.toString(codePoint))
                                            .withStyle(letterStyle)));
                    return Optional.empty();
                },
                Style.EMPTY);
        return letters;
    }
}
