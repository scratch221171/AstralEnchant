package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.minecraft.world.item.Items;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookSmeltingRecipePageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookTextPageModel;

public class EnchantmentShardEntry extends ItemEntry {

    public EnchantmentShardEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.ENCHANTMENT_SHARD;
    }

    @Override
    protected void generatePages() {

        page("desc", BookSpotlightPageModel::create).withItem(item()).withText(pageText("""
                Did burning a book seem like a waste? Don't worry. The part that matters is still right here in this shard.
                """, """
                　*本を燃やすなんてもったいない、と思っただろうか？心配はいらない。大事なところは、ちゃんとこの欠片に残っている。*
                """));

        page("recipe", () -> BookSmeltingRecipePageModel.create()
                .withRecipeId1(ModUtils.loc("enchantment_shard_smelting"))
                .withText(pageText(
                        """
                        Can be made by smelting any {0} in a {1} or {2}.
                        """,
                        """
                        　任意の{0}を{1}や{2}で精錬することで作れます。
                        """,
                        itemLink(Items.ENCHANTED_BOOK),
                        itemLink(Items.FURNACE),
                        itemLink((Items.BLAST_FURNACE)))));

        page("grindstone", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getAEItemLangKey(id()))
                .withText(pageText("""
                        Stripping an enchanted item at a {0} also drops one. An {1} or an item with nothing but curses gives none.
                        """, """
                        　エンチャントの付いたアイテムを{0}にかけて、エンチャントを剥がしたときにも1つ手に入ります。{1}と、呪いしか付いていないアイテムからは出ません。
                        """, itemLink(Items.GRINDSTONE), itemLink(Items.ENCHANTED_BOOK))));
    }
}
