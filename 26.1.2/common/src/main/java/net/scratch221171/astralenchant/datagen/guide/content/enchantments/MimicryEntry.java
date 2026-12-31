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
                        {0} mimics the attacks you have taken so far and adds small follow-up hits to your own. Fire, potion effects and knockback that came with an attack are mimicked too.   \s
                        By default, each follow-up deals 10%% of the geometric mean of the damage you took and the damage you deal. The most recently taken types are used, up to **(level\\*3) types**, and only the latest attack of each type is remembered.   \s
                        Dying makes you forget everything. Damage that bypasses invulnerability, such as the void or /kill, can't be learned.
                        """, """
                        　{0}は、これまでに受けた攻撃を真似て、自分の攻撃に小さな追撃を重ねます。攻撃と一緒に受けた炎上やポーション効果、ノックバックも真似ます。   \s
                        　追撃1回のダメージは、デフォルトでは、受けたダメージと自分が与えるダメージの相乗平均の10%%です。使われるのは、最近受けた種類から順に(レベル\\*3)種類までです。同じ種類の攻撃は、最後に受けたものだけを覚えます。   \s
                        　死ぬと、覚えた攻撃をすべて忘れます。奈落や/killなど、無敵を貫通するダメージは覚えられません。
                        """, translatedName())));

        addDetails(lookups);
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.POINTED_DRIPSTONE);
    }
}
