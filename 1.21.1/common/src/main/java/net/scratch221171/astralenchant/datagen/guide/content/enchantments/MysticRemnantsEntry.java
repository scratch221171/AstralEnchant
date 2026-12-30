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

public class MysticRemnantsEntry extends EnchantmentEntry {

    public MysticRemnantsEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.MYSTIC_REMNANTS;
    }

    @Override
    protected ResourceKey<Enchantment> key() {
        return AEEnchantments.MYSTIC_REMNANTS;
    }

    @Override
    protected void generatePages() {
        page("desc", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText(
                        """
                        Defeating certain enemies with a weapon enchanted with {0} has a random chance of granting special drops.
                        - Witch: {1}
                        - Wither: {2}
                        - Warden: {3}
                        - Bogged: {4}
                        - Allay: {5}
                        - Vex: {6}
                        - Enderman: {7}

                        The chance is (level\\*5)%%, and the number of rolls differs for each.
                        """,
                        """
                        　{0}を付けた武器で一部の敵を倒すと、特殊なドロップをランダムでいくつか得られます。
                        - ウィッチ: {1}
                        - ウィザー: {2}
                        - ウォーデン: {3}
                        - ボグド: {4}
                        - アレイ: {5}
                        - ヴェックス: {6}
                        - エンダーマン: {7}

                        確率は(レベル\\*5)%%、ロール数はそれぞれ異なります。
                        """,
                        translatedName(),
                        itemLink(Items.NETHER_WART),
                        itemLink(Items.WITHER_SKELETON_SKULL),
                        itemLink(Items.ECHO_SHARD),
                        itemLink(CommonUtil.getAEItem(ID.ROTTEN_BONE)),
                        itemLink(CommonUtil.getAEItem(ID.ALLAY_WING)),
                        itemLink(CommonUtil.getAEItem(ID.VEX_WING)),
                        itemLink(CommonUtil.getAEItem(ID.ENDER_HAND)))));

        page("disabled", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText(
                        """
                        If {0} is disabled in the config, defeating the enemies yourself drops the following materials even without the enchantment, with the same 5%% chance as level 1.
                        - {1}
                        - {2}
                        - {3}
                        - {4}
                        """,
                        """
                        　{0}が設定で無効になっている場合は、エンチャントなしで倒しても、次の素材がレベル1と同じ5%%の確率で得られます。
                        - {1}
                        - {2}
                        - {3}
                        - {4}
                        """,
                        translatedName(),
                        itemLink(CommonUtil.getAEItem(ID.ROTTEN_BONE)),
                        itemLink(CommonUtil.getAEItem(ID.ALLAY_WING)),
                        itemLink(CommonUtil.getAEItem(ID.VEX_WING)),
                        itemLink(CommonUtil.getAEItem(ID.ENDER_HAND)))));

        addDetails(lookups);
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.OMINOUS_BOTTLE);
    }
}
