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

public class EngineeringEntry extends EnchantmentEntry {

    public EngineeringEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.ENGINEERING;
    }

    @Override
    protected ResourceKey<Enchantment> key() {
        return AEEnchantments.ENGINEERING;
    }

    @Override
    protected void generatePages() {
        page("desc", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText("""
                        Tools with {0} also work as wrenches from other mods, while keeping everything they could already do. For example, sneak and right-click a machine from Mekanism or Applied Energistics 2 to pick it up.   \s
                        It has no effect on mods that only accept their own wrench.
                        """, """
                        　{0}を付けたツールは、元の機能はそのままに、他のmodのレンチとしても使えるようになります。例えば、MekanismやApplied Energistics 2の機械は、しゃがみながら右クリックすると回収できます。   \s
                        　専用のレンチしか受け付けないmodには効果がありません。
                        """, translatedName())));

        addDetails(lookups);
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.SMITHING_TABLE);
    }
}
