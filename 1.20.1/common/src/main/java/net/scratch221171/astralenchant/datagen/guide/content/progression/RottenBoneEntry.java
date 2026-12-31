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

public class RottenBoneEntry extends ItemEntry {

    public RottenBoneEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.ROTTEN_BONE;
    }

    @Override
    protected void generatePages() {

        page("desc", BookSpotlightPageModel::create).withItem(item()).withText(pageText("""
                A bone that rotted long ago, yet stubbornly refuses to break. Its owner must have been stubborn too.
                """, """
                　*とっくに朽ちているのに、折れることだけは頑なに拒んでいる骨。持ち主もきっと頑固だったのだろう。*
                """));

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
                        EntityType.STRAY.getDescriptionId()))
                .withEntityId(
                        BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.STRAY).toString()));
    }
}
