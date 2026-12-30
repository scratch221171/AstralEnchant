package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookCraftingRecipePageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookTextPageModel;

public class SealingWaxEntry extends ItemEntry {

    public SealingWaxEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.GLIMMERING_SEALING_WAX;
    }

    @Override
    protected void generatePages() {
        page("desc", BookSpotlightPageModel::create).withItem(item()).withText(pageText("""
                Wax with a shard kneaded into it. Whatever it seals looks as if it were enchanted, and if it truly is, the wax will gladly keep the secret instead.
                """, """
                　*欠片を練り込んだ蝋。これで封をした品は、まるで魔法がかかっているかのように見える。もし本当にかかっているなら、逆にそれを隠し通してくれる。*
                """));

        page("recipe", () -> BookCraftingRecipePageModel.create()
                .withRecipeId1(ModUtils.loc(ID.GLIMMERING_SEALING_WAX)));

        page("usage", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getAEItemLangKey(id()))
                .withText(pageText("""
                        Craft it together with any item to give that item an enchantment glint, or to remove the glint if it already has one. Doing it again reverts it.   \s
                        This is purely visual: enchantments and abilities stay the same.
                        """, """
                        　作業台で好きなアイテムと合成すると、エンチャントの輝きが付きます。もとから輝いているアイテムなら、逆に輝きが消えます。もう一度合成すると、元に戻ります。   \s
                        　変わるのは見た目だけで、エンチャントや性能はそのままです。
                        """)));
    }
}
