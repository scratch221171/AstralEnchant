package net.scratch221171.astralenchant.client.enchantment.handler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringDecomposer;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.AEUtil;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.config.ServerConfig;
import net.scratch221171.astralenchant.mixin.client.ClientTextTooltipAccessor;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jspecify.annotations.Nullable;

public class CurseOfIgnoranceClientHandler {

    private static final String IGNORANCE_KEY = CommonUtil.getLangKey(AEEnchantments.CURSE_OF_IGNORANCE);
    private static final String IGNORANCE_DESC_KEY = CommonUtil.getDescLangKey(AEEnchantments.CURSE_OF_IGNORANCE);

    /** 崩し終えた文字の目印。後ろに、読めるまま残すアイテムの名前を続ける */
    private static final String MARKER = CommonUtil.getLangKey(AEEnchantments.CURSE_OF_IGNORANCE) + ":";

    /** 呪われたアイテムのツールチップを描いている間だけ値が入る */
    private static @Nullable String visibleName;

    public static void makeUnreadable(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        if (AEUtil.getEnchantmentLevel(AEEnchantments.CURSE_OF_IGNORANCE, stack) <= 0) return;
        boolean hideName = ServerConfig.EnchantmentSettings.CurseOfIgnorance.HIDE_NAME.getAsBoolean();
        String marker = MARKER + (hideName ? "" : stack.getHoverName().getString());

        var tooltip = event.getToolTip();
        for (int i = hideName ? 0 : 1; i < tooltip.size(); i++) {
            Component line = tooltip.get(i);
            boolean isCurse =
                    AEUtil.isTranslationOf(line, IGNORANCE_KEY) || AEUtil.isTranslationOf(line, IGNORANCE_DESC_KEY);
            tooltip.set(
                    i, isCurse ? line.copy().withStyle(style -> style.withInsertion(marker)) : scramble(line, marker));
        }
    }

    private static Component scramble(Component original, String marker) {
        MutableComponent result =
                Component.empty().withStyle(original.getStyle().withInsertion(marker));

        var random = RandomSource.create();
        // 色コードを1文字ずつに分けると、その一部が文字として出てしまう
        StringDecomposer.iterateFormatted(selfText(original), Style.EMPTY, (index, style, codePoint) -> {
            scramble(random, codePoint, (text, obfuscated) -> {
                var part = Component.literal(text).withStyle(style);
                result.append(obfuscated ? part.withStyle(ChatFormatting.OBFUSCATED) : part);
            });
            return true;
        });

        for (Component sibling : original.getSiblings()) {
            result.append(scramble(sibling, marker));
        }

        return result;
    }

    private static String selfText(Component original) {
        StringBuilder sb = new StringBuilder();
        original.getContents().visit(s -> {
            sb.append(s);
            return Optional.empty(); // 空を返し続けることで全内容を集める
        });
        return sb.toString();
    }

    private static void scramble(RandomSource random, int codePoint, BiConsumer<String, Boolean> output) {
        String text = Character.toString(codePoint);
        int r = Character.isWhitespace(codePoint) ? 0 : random.nextInt(100);
        if (r < 25) {
            output.accept(text, r >= 20);
        } else {
            var font = Minecraft.getInstance().font;
            output.accept("|".repeat(font.width(text) / font.width("|")), false);
        }
    }

    /** ツールチップの一覧に加えず、描くときに直接文字を書き足すmodもあるため、描いている間は目印の無い文字も崩す */
    public static void drawTooltip(List<ClientTooltipComponent> components, Runnable draw) {
        String outer = visibleName;
        visibleName = findVisibleName(components);
        try {
            draw.run();
        } finally {
            visibleName = outer;
        }
    }

    private static @Nullable String findVisibleName(List<ClientTooltipComponent> components) {
        var name = new MutableObject<String>();
        for (var component : components) {
            if (!(component instanceof ClientTextTooltipAccessor line)) continue;
            // 目印は行全体に付いているので、最初の文字だけ調べればよい
            line.astralenchant$getText().accept((index, style, codePoint) -> {
                if (isMarked(style)) name.setValue(style.getInsertion().substring(MARKER.length()));
                return false;
            });
            if (name.getValue() != null) break;
        }
        return name.getValue();
    }

    private static boolean isMarked(Style style) {
        return style.getInsertion() != null && style.getInsertion().startsWith(MARKER);
    }

    public static FormattedCharSequence hideAddedText(FormattedCharSequence text) {
        if (visibleName == null) return text;

        var random = RandomSource.create();
        var plainText = new StringBuilder();
        // 影と本体で2回読まれるので、先にすべて決めておく
        List<FormattedCharSequence> parts = new ArrayList<>();
        text.accept((index, style, codePoint) -> {
            plainText.appendCodePoint(codePoint);
            if (isMarked(style)) {
                parts.add(FormattedCharSequence.codepoint(codePoint, style));
            } else {
                scramble(
                        random,
                        codePoint,
                        (part, obfuscated) -> parts.add(
                                FormattedCharSequence.forward(part, obfuscated ? style.withObfuscated(true) : style)));
            }
            return true;
        });
        return visibleName.contains(plainText) ? text : FormattedCharSequence.composite(parts);
    }

    public static String hideAddedText(String text) {
        if (visibleName == null || text == null || visibleName.contains(text)) return text;

        var random = RandomSource.create();
        var result = new StringBuilder();
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            i += Character.charCount(codePoint);
            if (codePoint == ChatFormatting.PREFIX_CODE && i < text.length()) {
                result.append(ChatFormatting.PREFIX_CODE).append(text.charAt(i++));
            } else {
                scramble(random, codePoint, (part, obfuscated) -> result.append(part));
            }
        }
        return result.toString();
    }
}
