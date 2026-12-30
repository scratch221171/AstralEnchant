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

public class DistortionEntry extends EnchantmentEntry {

    public DistortionEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.DISTORTION;
    }

    @Override
    protected ResourceKey<Enchantment> key() {
        return AEEnchantments.DISTORTION;
    }

    @Override
    protected void generatePages() {
        page("desc", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText("""
                        {0} makes missed attacks land. An attack hitbox that did not connect with an entity is redirected to the nearest entity along the line of sight, and by default the allowed angle increases by 7.5° per level. Your pets and allies are never chosen.   \s
                        If the line of sight is aimed at a block, the attack registers when that block has no hitbox (such as {1} or {2}) or is thin like a carpet. On any other block, it registers only while holding something that is not a mining tool, such as a sword.
                        """, """
                        　{0}は外れた攻撃を命中させます。エンティティにあたっていない攻撃判定をプレイヤーの視線から一番近いエンティティに与え、デフォルトではレベル毎に許容角度が7.5°増加します。自分のペットや味方は対象になりません。   \s
                        　視線の先がブロックである場合、当たり判定を持たないブロック({1}や{2}など)か、カーペットのような薄いブロックであれば攻撃判定が発生します。それ以外のブロックでは、剣など採掘用の道具ではないものを持っているときのみ発生します。
                        """, translatedName(), itemLink(Items.TALL_GRASS), itemLink(Items.COBWEB))));

        addDetails(lookups);
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.FISHING_ROD);
    }
}
