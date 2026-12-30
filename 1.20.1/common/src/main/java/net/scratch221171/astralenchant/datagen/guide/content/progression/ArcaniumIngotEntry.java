package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.minecraft.world.item.Items;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookCraftingRecipePageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookTextPageModel;

public class ArcaniumIngotEntry extends ItemEntry {

    public ArcaniumIngotEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.ARCANIUM_INGOT;
    }

    @Override
    protected void generatePages() {
        page("desc", BookSpotlightPageModel::create)
                .withItem(item())
                .withText(pageText(
                        """
                        A soft, pale purple alloy made by kneading {0} into {1} and {2}.   \s
                        It does not look much different from ordinary metal, but its excellent conductivity makes it an ideal seedbed for crystal growth.
                        """,
                        """
                        　*{0}を{1}と{2}に練り込むことで作れる、淡い紫色の柔らかい合金。*   \s
                        　*見た目は一般的な金属と大きく変わらないが、伝導性の良さゆえ結晶の苗床としてはうってつけだ。*
                        """,
                        itemLink(CommonUtil.getAEItem(ID.ARCANE_QUARTZ_TINY_DUST)),
                        itemLink(Items.IRON_INGOT),
                        itemLink(Items.GOLD_NUGGET)));

        page("recipe", () -> BookCraftingRecipePageModel.create()
                .withRecipeId1(ModUtils.loc("arcanium_ingot_from_arcane_quartz")));

        page("gear", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getAEItemLangKey(id()))
                .withText(pageText("""
                        Can be made into armor and tools. They take enchantments very well, and when one breaks, its enchantments are left behind as a book.   \s
                        The tools are about as good as iron ones, except that the sword swings slightly faster and the others mine slightly faster.
                        """, """
                        　防具とツールの材料になります。どちらもエンチャントがとても付きやすく、壊れると、付いていたエンチャントが本として残ります。   \s
                        　ツールの性能は鉄とほぼ同じですが、剣は攻撃が、それ以外は採掘が少し速くなっています。
                        """)));
    }
}
