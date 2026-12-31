package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.minecraft.world.item.Items;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookCraftingRecipePageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;

public class ArcaneQuartzTinyDustEntry extends ItemEntry {

    public ArcaneQuartzTinyDustEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.ARCANE_QUARTZ_TINY_DUST;
    }

    @Override
    protected void generatePages() {
        page("desc", BookSpotlightPageModel::create)
                .withItem(item())
                .withText(pageText("""
                Perfectly good {0}, ground to bits. No sneezing.
                """, """
                　*せっかくの{0}を粉々にしたもの。くしゃみは厳禁。*
                """, itemLink(CommonUtil.getAEItem(ID.ARCANE_QUARTZ))));

        page("recipe", () -> BookCraftingRecipePageModel.create()
                .withRecipeId1(ModUtils.loc(id()))
                .withText(pageText("""
                        **Can also be obtained by crushing {1} with {0}.**
                        """, """
                        　**{0}で{1}を粉砕しても得られます。**
                        """, itemLink(Items.ANVIL), itemLink(CommonUtil.getAEItem(ID.ARCANE_QUARTZ)))));
    }
}
