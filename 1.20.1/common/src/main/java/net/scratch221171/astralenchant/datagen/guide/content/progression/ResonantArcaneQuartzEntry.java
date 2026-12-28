package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.util.CommonUtil;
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

        page("desc", BookSpotlightPageModel::create)
                .withItem(item())
                .withText(pageText("""
                        A crystal that has been partially transformed as Sculk encroaches upon {0}.
                        Its pulsing resonance will likely be the key to reaching even greater heights.
                        """, """
                        　*{0}をスカルクが侵食し、半ば変質した結晶。*
                        　*脈打つ残響は、さらなる高みへの鍵となるだろう。*
                        """, itemLink(CommonUtil.getAEItem(ID.GROWN_ARCANE_QUARTZ))));

        page("recipe", () -> BookCraftingRecipePageModel.create().withRecipeId1(ModUtils.loc(id())));
    }
}
