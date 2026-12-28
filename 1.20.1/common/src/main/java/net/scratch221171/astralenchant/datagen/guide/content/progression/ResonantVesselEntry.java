package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookCraftingRecipePageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;

public class ResonantVesselEntry extends ItemEntry {

    public ResonantVesselEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.RESONANT_VESSEL;
    }

    @Override
    protected void generatePages() {

        page("desc", BookSpotlightPageModel::create).withItem(item()).withText(pageText("""
                A tome that uses the power of Sculk to maximize its resonance with enchantments.   \s
                It is likely indispensable for drawing in higher-tier, more delicate enchantments.
                """, """
                　*スカルクの力を用いて、エンチャントとの共鳴を極限まで高めた書物。*   \s
                　*より高位で繊細なエンチャントを引き寄せるには必要不可欠だろう。*
                """));

        page("recipe", () -> BookCraftingRecipePageModel.create().withRecipeId1(ModUtils.loc(id())));
    }
}
