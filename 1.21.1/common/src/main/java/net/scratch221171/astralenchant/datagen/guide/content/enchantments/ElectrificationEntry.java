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

public class ElectrificationEntry extends EnchantmentEntry {

    public ElectrificationEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.ELECTRIFICATION;
    }

    @Override
    protected ResourceKey<Enchantment> key() {
        return AEEnchantments.ELECTRIFICATION;
    }

    @Override
    protected void generatePages() {
        page("desc", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText("""
                        {0} lets ordinary tools, weapons and armor store energy (FE). Charge them with the chargers of other mods. While there is energy left, mining speed and attack damage (or the damage of shots, for bows and crossbows) become 2, 3 or 5 times higher, depending on the level.   \s
                        In return, durability drops (multiplier)^2 times as fast, and each point that would normally be lost also costs 200\\*(multiplier)^2 FE. An unbreakable item pays for its durability with energy instead, adding another 200\\*(multiplier)^2 FE per point.   \s
                        Once there is not enough energy, everything goes back to normal.
                        """, """
                        　{0}を付けると、普通のツールや武器、防具に電力(FE)をためられるようになります。充電には、他のmodの充電器を使います。電力がある間は、採掘速度と攻撃力(弓とクロスボウは、撃った弾のダメージ)が、レベルに応じて2倍、3倍、5倍になります。   \s
                        　その代わり、耐久値は(倍率)^2倍の速さで減り、本来減る耐久値1につき 200\\*(倍率)^2 FEの電力も使います。壊れないアイテムは、減らない耐久値の分も電力で払うため、1につき 200\\*(倍率)^2 FEが加わります。   \s
                        　電力が足りなくなると、すべて元に戻ります。
                        """, translatedName())));

        page("armor", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText("""
                        For armor, the damage left after armor and enchantments is divided by   \s
                        1 + (sum of (multiplier - 1) over all pieces) / 4   \s
                        so a full set at level 3 cuts it to one fifth. Damage that ignores armor is not reduced.   \s
                        The capacity is 100000\\*4^(level - 1) FE.   \s
                        When you want to save energy, turn it off at the {0}. The stored energy is kept.   \s
                        Items that already run on energy get this capacity on top of their own, and pay as much as unbreakable items do.
                        """, """
                        　防具では、防具とエンチャントで軽減した後のダメージを、さらに   \s
                        1 + (各部位の(倍率 - 1)の合計) / 4   \s
                        で割ります。レベル3を全身に付けると、5分の1になります。防具を無視するダメージは減りません。   \s
                        　容量は 100000\\*4^(レベル - 1) FEです。   \s
                        　電力を節約したいときは、{0}で無効にできます。ためた電力は残ります。   \s
                        　もともと電力で動くアイテムでは、本来の容量に上乗せされ、壊れないアイテムと同じだけ電力を使います。
                        """, itemLink(CommonUtil.getAEItem(ID.ENCHANTERS_WORKBENCH)))));

        addDetails(lookups);
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.LIGHTNING_ROD);
    }
}
