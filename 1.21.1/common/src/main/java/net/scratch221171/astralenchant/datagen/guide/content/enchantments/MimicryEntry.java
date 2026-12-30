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

public class MimicryEntry extends EnchantmentEntry {

    public MimicryEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.MIMICRY;
    }

    @Override
    protected ResourceKey<Enchantment> key() {
        return AEEnchantments.MIMICRY;
    }

    @Override
    protected void generatePages() {
        page("desc", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText("""
                        {0} mimics the types of damage you have taken so far and adds small follow-up hits to your attacks. By default, each type deals 10%% of the original damage.   \s
                        The most recently taken types are used, up to **(level\\*3) types**. Types that bypass armor, such as poison and magic, still do so as follow-up hits.   \s
                        You keep what you have learned even after death. Damage that bypasses invulnerability, such as the void or /kill, can't be learned.
                        """, """
                        　{0}は、これまでに受けたダメージの種類を真似て、攻撃に小さな追撃を重ねます。デフォルトでは、1種類につき元のダメージの10%%を与えます。   \s
                        　追撃に使われるのは、最近受けた種類から順に、(レベル\\*3)種類までです。毒や魔法など、防具を貫通する種類は追撃でも貫通します。   \s
                        　覚えた種類は死んでも失われません。奈落や/killなど、無敵を貫通するダメージは覚えられません。
                        """, translatedName())));

        addDetails(lookups);
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.POINTED_DRIPSTONE);
    }
}
