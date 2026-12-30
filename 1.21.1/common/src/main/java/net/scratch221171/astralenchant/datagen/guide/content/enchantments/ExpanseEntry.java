package net.scratch221171.astralenchant.datagen.guide.content.enchantments;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scratch221171.astralenchant.ID;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.util.EnchantmentEntry;

public class ExpanseEntry extends EnchantmentEntry {

    public ExpanseEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.EXPANSE;
    }

    @Override
    protected ResourceKey<Enchantment> key() {
        return AEEnchantments.EXPANSE;
    }

    @Override
    protected void generatePages() {
        page("desc", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText("""
                        *{0} is a [Curios](https://modrinth.com/mod/curios) integration feature, and **is disabled if Curios is not installed!***   \s
                        {0} only affects Curios items, increasing the number of Curio slots the item occupies. By default, this effect does not stack: among the items worn in the same type of slot, only the one with the highest level takes effect.
                        """, """
                        　*{0}は[Curios](https://modrinth.com/mod/curios)連携要素であり、**Curiosが存在しない場合無効化されます！***   \s
                        　{0}はCuriosアイテムにのみ効果を発揮し、装着されているCurioスロットを増やします。デフォルトでは効果は重複せず、同じ種類のスロットに着けたもののうち、最もレベルの高い1つだけが効果を発揮します。
                        """, translatedName())));

        addDetails(lookups);
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.ENDER_CHEST);
    }
}
