package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookSpotlightPageModel;
import net.minecraft.world.item.Items;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;

public class GrownArcaneQuartzEntry extends ItemEntry {

    public GrownArcaneQuartzEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.GROWN_ARCANE_QUARTZ;
    }

    @Override
    protected void generatePages() {

        page("desc", BookSpotlightPageModel::create)
                .withItem(item())
                .withText(pageText("""
                Fully grown {0}, with an ingot as its seedbed. The alloy has been completely drained as nourishment, and not a sliver of it is left.
                """, """
                　*インゴットを苗床にして、育ちきった{0}。合金は養分としてすっかり吸い尽くされ、もうひとかけらも残っていない。*
                """, itemLink(CommonUtil.getAEItem(ID.ARCANE_QUARTZ))));

        page("recipe", () -> BookSpotlightPageModel.create()
                .withItem(Items.BREWING_STAND)
                .withTitle(CommonUtil.getAEItemLangKey(id()))
                .withText(pageText(
                        """
                        Can be brewed by adding {1}, {2}, {3}, and {4} in order to {0}.
                        """,
                        """
                        {0}に順番に{1}、{2}、{3}、{4}を加えることで醸造できます。
                        """,
                        itemLink(CommonUtil.getAEItem(ID.BUDDING_ARCANIUM_INGOT)),
                        itemLink(
                                "item.minecraft.potion.effect.regeneration",
                                Items.POTION,
                                "potion_contents={potion:\"long_regeneration\"}"),
                        itemLink(
                                "item.minecraft.potion.effect.healing",
                                Items.POTION,
                                "potion_contents={potion:\"strong_healing\"}"),
                        itemLink(
                                "item.minecraft.potion.effect.fire_resistance",
                                Items.POTION,
                                "potion_contents={potion:\"long_fire_resistance\"}"),
                        itemLink(
                                "item.minecraft.potion.effect.strength",
                                Items.POTION,
                                "potion_contents={potion:\"strong_strength\"}"))));
    }
}
