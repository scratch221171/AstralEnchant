package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.minecraft.world.item.Items;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookCraftingRecipePageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;

public class ArcaneQuartzDustEntry extends ItemEntry {

    public ArcaneQuartzDustEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.ARCANE_QUARTZ_DUST;
    }

    @Override
    protected void generatePages() {
        page("desc", BookSpotlightPageModel::create).withItem(item()).withText(pageText("""
                What was once ground to bits, gathered up again. It will never go back to being a crystal, but as a material it is simpler and easier to handle this way.
                """, """
                　*粉々にしたものを、もう一度集めたもの。結晶には戻らないが、素材としてはこちらのほうが素直で扱いやすい。*
                """));

        page("recipe", () -> BookCraftingRecipePageModel.create()
                .withRecipeId1(ModUtils.loc(id()))
                .withText(pageText(
                        """
                        **Can also be obtained by crushing {1} with {0}.**
                        """, """
                        **{0}で{1}を粉砕しても得られます。**
                        """, itemLink(Items.ANVIL), itemLink(CommonUtil.getAEItem(ID.GROWN_ARCANE_QUARTZ)))));
    }
}
