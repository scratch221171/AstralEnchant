package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookCraftingRecipePageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;

public class ArcaneQuartzEntry extends ItemEntry {

    public ArcaneQuartzEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.ARCANE_QUARTZ;
    }

    @Override
    protected void generatePages() {
        page("desc", BookSpotlightPageModel::create).withItem(item()).withText(pageText("""
                A shard, quartz and amethyst made into a single crystal. Once you have made one, your chests will slowly but surely turn purple.
                """, """
                　*欠片とクォーツとアメジストをひとつにした結晶。これを作ったが最後、あなたのチェストは少しずつ紫色に染まっていく。*
                """));

        page("recipe", () -> BookCraftingRecipePageModel.create().withRecipeId1(ModUtils.loc(id())));
    }
}
