package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.util.CommonUtil;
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

        page("desc", BookSpotlightPageModel::create)
                .withItem(item())
                .withText(pageText("""
                A vessel imbued with {0}. It picks up even the faint resonance of enchantments that an ordinary vessel would miss. Please keep quiet while you work.
                """, """
                　*{0}を宿した依代。普通の依代では拾えない、かすかなエンチャントの響きまで聞き取ってくれる。作業中は、なるべくお静かに。*
                """, itemLink(CommonUtil.getAEItem(ID.RESONANT_ARCANE_QUARTZ))));

        page("recipe", () -> BookCraftingRecipePageModel.create().withRecipeId1(ModUtils.loc(id())));
    }
}
