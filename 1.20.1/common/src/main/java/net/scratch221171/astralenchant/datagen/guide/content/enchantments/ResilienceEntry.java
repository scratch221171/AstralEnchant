package net.scratch221171.astralenchant.datagen.guide.content.enchantments;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.util.EnchantmentEntry;
import net.scratch221171.astralenchant.datagen.util.page.BookTextPageModel;

public class ResilienceEntry extends EnchantmentEntry {

    public ResilienceEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.RESILIENCE;
    }

    @Override
    protected ResourceKey<Enchantment> key() {
        return AEEnchantments.RESILIENCE;
    }

    @Override
    protected void generatePages() {
        page("desc", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText(
                        """
                        While {0} is applied, the cooldown duration of all items is reduced.   \s
                        In vanilla, only {1}, {2}, and {3} benefit from this, but it also affects modded items.
                        """,
                        """
                        　{0}を付けていると、全てのアイテムのクールダウン時間が短縮されます。   \s
                        　バニラで恩恵を受けるのは{1}、{2}、{3}だけですが、modアイテムにも効果があります。
                        """,
                        translatedName(),
                        itemLink(Items.ENDER_PEARL),
                        itemLink(Items.CHORUS_FRUIT),
                        itemLink(Items.SHIELD))));

        addDetails();
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.CLOCK);
    }
}
