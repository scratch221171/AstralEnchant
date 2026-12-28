package net.scratch221171.astralenchant.client.gui.guide;

import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.book.RenderedBookTextHolder;
import com.klikli_dev.modonomicon.client.gui.book.markdown.MarkdownComponentRenderUtils;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;

/**
 * ガイドの長い文章を縮めて、1ページに収める。
 * <p>
 * 1.21以降のModonomiconには同じ機能があるが、1.20.1の版ではページの下にはみ出してしまう。
 **/
public final class GuideTextFitter {
    private static final int PAGE_HEIGHT = 155;
    private static final int LINE_HEIGHT = 9;
    private static final int LIST_INDENT = 10;
    private static final float STEP = 0.01F;
    private static final float MIN_SCALE = 0.3F;

    // 言語を切り替えると文章ごと作り直されるので、古い結果が使われることはない
    private static final Map<BookTextHolder, Float> CACHE = new WeakHashMap<>();

    private GuideTextFitter() {}

    /**
     * @param y 文章の上端。ページの上端からの距離
     * @return 文章の拡大率。縮める必要がなければ1
     */
    public static float getScale(Book book, BookTextHolder text, Font font, int y, int width) {
        if (!(text instanceof RenderedBookTextHolder rendered)
                || !book.getId().equals(ModUtils.loc(ID.ENCHANTERS_GUIDE))) return 1;
        return CACHE.computeIfAbsent(text, key -> {
            float scale = 1;
            while (scale > MIN_SCALE && getHeight(rendered, font, width, scale) > PAGE_HEIGHT - y) scale -= STEP;
            return scale;
        });
    }

    private static float getHeight(RenderedBookTextHolder text, Font font, int width, float scale) {
        int scaledWidth = (int) (width / scale);
        int lines = 0;
        for (var component : text.getRenderedText()) {
            lines += MarkdownComponentRenderUtils.wrapComponents(
                            component, scaledWidth, scaledWidth - LIST_INDENT, font)
                    .size();
        }
        return lines * LINE_HEIGHT * scale;
    }
}
