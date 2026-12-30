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

public class RenownEntry extends EnchantmentEntry {

    public RenownEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.RENOWN;
    }

    @Override
    protected ResourceKey<Enchantment> key() {
        return AEEnchantments.RENOWN;
    }

    @Override
    protected void generatePages() {
        page("desc", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText("""
                        Weak mobs that know your name no longer attack you while you wear headgear with {0}. The more advancements you have made, the stronger the mobs you can keep away.   \s
                        By default, it works on mobs whose maximum health is at or below   \s
                        (level)\\*(advancements)²/400   \s
                        Only advancements shown on the advancement screen are counted.   \s
                        Mobs still fight back when you attack them, and bosses are not affected.
                        """, """
                        　{0}を付けた頭の防具を身に着けていると、あなたの名を知る弱いモブが襲ってこなくなります。達成した進捗が多いほど、強いモブも避けられます。   \s
                        　デフォルトでは、最大体力が   \s
                        (レベル)\\*(進捗の数)²/400   \s
                        以下のモブに効果があります。進捗は、進捗画面に表示されるものだけを数えます。   \s
                        　こちらから攻撃した場合は反撃されます。また、ボスには効果がありません。
                        """, translatedName())));

        addDetails(lookups);
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.GOAT_HORN);
    }
}
