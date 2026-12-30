package net.scratch221171.astralenchant.datagen.guide.content.progression;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.guide.content.EnchantmentCategory;
import net.scratch221171.astralenchant.datagen.util.ItemEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookEntityPageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookSpotlightPageModel;
import net.scratch221171.astralenchant.datagen.util.page.BookTextPageModel;

public class EnderHandEntry extends ItemEntry {

    public EnderHandEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.ENDER_HAND;
    }

    @Override
    protected void generatePages() {

        page("desc", BookSpotlightPageModel::create).withItem(item()).withText(pageText("""
                The long fingers of an Enderman. Even without their owner, they still tremble faintly, trying to grasp the space you gaze upon.
                """, """
                　*エンダーマンの長い指。主を失った今もなお、見つめた先の空間を掴もうとして、かすかに震えている。*
                """));

        page("usage", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getAEItemLangKey(id()))
                .withText(pageText("""
                        Right-click to teleport onto the block you are looking at, or in front of it if it is too tall to stand on.   \s
                        **Right-click while sneaking** to pass through the wall you are looking at, into the first open space behind it.   \s
                        There is no distance limit, but by default it takes 1 hunger for every 10 blocks. The item itself is not consumed.   \s
                        The destination is not guaranteed to be safe. Even lava or the void won't stop you!
                        """, """
                        　右クリックすると、見ているブロックの上へ瞬間移動します。上に立てない高い壁なら、その手前へ移動します。   \s
                        　**しゃがみながら右クリック**すると、見ている壁を通り抜けて、その先の最初の空間へ移動します。   \s
                        　距離に制限はありませんが、デフォルトでは10ブロックごとに満腹度を1消費します。アイテムは消費されません。   \s
                        　移動先が安全とは限りません。溶岩の上でも奈落でも、構わず移動します！
                        """)));

        page("entity", () -> BookEntityPageModel.create()
                .withText(pageText(
                        """
                        Rarely dropped when defeating <t>{1}<t> with a weapon enchanted with <t>{0}<t>.
                        """,
                        """
                        <t>{0}<t>を付けた武器で<t>{1}<t>を倒すと稀にドロップします。
                        """,
                        entryLink(
                                CommonUtil.getLangKey(AEEnchantments.MYSTIC_REMNANTS),
                                EnchantmentCategory.CATEGORY_ID,
                                ID.MYSTIC_REMNANTS),
                        EntityType.ENDERMAN.getDescriptionId()))
                .withEntityId(BuiltInRegistries.ENTITY_TYPE
                        .getKey(EntityType.ENDERMAN)
                        .toString()));
    }
}
