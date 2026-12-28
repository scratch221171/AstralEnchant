package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import net.minecraft.world.item.Items;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.guide.content.EnchantmentCategory;
import net.scratch221171.astralenchant.datagen.util.AEEntryProvider;
import net.scratch221171.astralenchant.datagen.util.page.BookTextPageModel;

public class FeatherTouchEntryRedirectEntry extends AEEntryProvider {
    public FeatherTouchEntryRedirectEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected void generatePages() {
        // この版のModonomiconは別の記事を直接開けないため、リンクだけのページを置く
        page("link", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(AEEnchantments.FEATHER_TOUCH))
                .withText(pageText(
                        """
                        See the article on {0}.
                        """,
                        """
                        　{0}の記事を参照してください。
                        """,
                        entryLink(
                                "<t>" + CommonUtil.getLangKey(AEEnchantments.FEATHER_TOUCH) + "<t>",
                                EnchantmentCategory.CATEGORY_ID,
                                ID.FEATHER_TOUCH))));
    }

    @Override
    protected String entryName() {
        return "redirect to: Feather Touch";
    }

    @Override
    protected String entryNameJa() {
        return "「フェザータッチ」へリダイレクト";
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.ENCHANTED_BOOK);
    }

    @Override
    protected String entryId() {
        return "redirect_" + ID.FEATHER_TOUCH;
    }
}
