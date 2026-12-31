package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookCraftingRecipePageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;

public class ResonantArcaneQuartzEntry extends ItemEntry {

    public ResonantArcaneQuartzEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.RESONANT_ARCANE_QUARTZ;
    }

    @Override
    protected void generatePages() {

        page("desc", BookSpotlightPageModel::create).withItem(item()).withText(pageText("""
                A crystal invaded by sculk and half turned into something else. Sounds that no one remembers anymore still echo inside it.
                """, """
                　*スカルクに侵食され、半分ほど別のものに変わった結晶。もう誰も覚えていない音が、今も中で響き続けている。*
                """));

        page("recipe", () -> BookCraftingRecipePageModel.create().withRecipeId1(ModUtils.loc(id())));
    }
}
