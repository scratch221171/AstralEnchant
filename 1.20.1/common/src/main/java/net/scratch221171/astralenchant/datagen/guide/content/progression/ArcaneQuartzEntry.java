package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.minecraft.world.item.Items;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.util.CommonUtil;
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
        page("desc", BookSpotlightPageModel::create)
                .withItem(item())
                .withText(pageText(
                        """
                        A material born by possessing plain {1} and {2} with {0}, the crystallized remains of burned-out knowledge.   \s
                        This faintly glowing crystal is the fruit of the pursuit of knowledge by the ancient enchanters. Whoever handles it must never forget its weight and value.
                        """,
                        """
                        　*燃え尽きた知識の結晶である{0}を、まっさらな{1}と{2}に憑依させることで生まれる素材。*   \s
                        　*淡く輝くこの結晶は、古のエンチャンターたちの探究の成果である。扱う者は、その重みと価値を決して忘れてはならない。*
                        """,
                        itemLink(CommonUtil.getAEItem(ID.ENCHANTMENT_SHARD)),
                        itemLink(Items.QUARTZ),
                        itemLink(Items.AMETHYST_SHARD)));

        page("recipe", () -> BookCraftingRecipePageModel.create().withRecipeId1(ModUtils.loc(id())));
    }
}
