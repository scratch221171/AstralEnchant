package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookCraftingRecipePageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;

public class EnchantmentVesselEntry extends ItemEntry {

    public EnchantmentVesselEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.ENCHANTMENT_VESSEL;
    }

    @Override
    protected void generatePages() {

        page("desc", BookSpotlightPageModel::create).withItem(item()).withText(pageText("""
                A book with nothing written in it. It is not meant for reading, but for holding enchantments. Which one it ends up holding depends on the materials you choose.
                """, """
                　*何も書かれていない本。読むためではなく、エンチャントを宿すためのものだ。何が宿るかは、あなたが選ぶ素材しだい。*
                """));

        page("recipe", () -> BookCraftingRecipePageModel.create().withRecipeId1(ModUtils.loc(id())));
    }
}
