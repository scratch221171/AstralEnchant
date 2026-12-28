package net.scratch221171.astralenchant.datagen.guide;

import com.klikli_dev.modonomicon.api.datagen.BookProvider;
import com.klikli_dev.modonomicon.api.datagen.ModonomiconLanguageProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookModel;
import net.minecraft.data.PackOutput;
import net.scratch221171.astralenchant.Constants;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.datagen.guide.content.EnchantmentCategory;
import net.scratch221171.astralenchant.datagen.guide.content.ProgressionCategory;

public class EnchantersGuideBook extends BookProvider {
    private static final String JA_JP = "ja_jp";

    public EnchantersGuideBook(PackOutput output, ModonomiconLanguageProvider enUs, ModonomiconLanguageProvider jaJp) {
        super(ID.ENCHANTERS_GUIDE, output, Constants.MODID, enUs, jaJp);
    }

    @Override
    protected BookModel generateBook() {
        lang().add(context().bookName(), "Enchanter's Guide");
        lang().add(context().bookTooltip(), "A must-read for first-year students!");
        lang(JA_JP).add(context().bookName(), "エンチャンターの手引き");
        lang(JA_JP).add(context().bookTooltip(), "一年生課程必修の一冊！");

        return BookModel.create(modLoc(bookId()), context().bookName())
                .withTooltip(context().bookTooltip())
                .withGenerateBookItem(false)
                .withCustomBookItem(ModUtils.loc(ID.ENCHANTERS_GUIDE))
                .withBookTextOffsetX(5)
                .withBookTextOffsetY(0) // no top offset
                .withBookTextOffsetWidth(-5)
                .withAllowOpenBooksWithInvalidLinks(true)
                .withCategories(
                        new ProgressionCategory(this).generate().withSortNumber(0),
                        new EnchantmentCategory(this).generate().withSortNumber(1));
    }

    @Override
    protected void registerDefaultMacros() {}
}
