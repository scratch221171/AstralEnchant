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

public class ReprisalEntry extends EnchantmentEntry {

    public ReprisalEntry(CategoryProvider parent) {
        super(parent);
    }

    @Override
    protected String id() {
        return ID.REPRISAL;
    }

    @Override
    protected ResourceKey<Enchantment> key() {
        return AEEnchantments.REPRISAL;
    }

    @Override
    protected void generatePages() {
        page("desc", () -> BookTextPageModel.create()
                .withTitle(CommonUtil.getLangKey(key()))
                .withText(pageText("""
                        {0} stores the attacks you take and returns them to whatever you hit next, one per hit, newest first. Projectiles come back as the very same projectile, and melee attacks as a blow from the weapon the enemy used, so fire, potion effects and the like come along too.   \s
                        By default, up to **(level) attacks** are stored. Projectiles deal 50%% of their own damage, and other attacks 50%% of the damage you took, before armor and resistance. Damage from potion effects is not reduced.   \s
                        You still learn an attack that Resistance or Absorption brought down to zero, but not one your shield fully blocked. Damage with no attacker behind it, such as falling, cannot be learned. Dying makes you forget everything.
                        """, """
                        　{0}は、受けた攻撃をためておき、次に攻撃を当てた相手に、新しいものから1回ずつ返します。飛び道具は同じ弾で、近接攻撃は敵が持っていた武器で返すので、炎上やポーション効果なども付いてきます。やられた分は、きっちりお返ししましょう。   \s
                        　デフォルトでは、**(レベル)回分**までためられます。返すダメージは、飛び道具ならその弾自身のダメージの50%%、それ以外は防具や耐性で減る前の、受けたダメージの50%%です。ポーション効果によるダメージは減りません。   \s
                        　耐性や衝撃吸収で0になった攻撃もためられますが、盾で防ぎきった攻撃はためられません。落下など、攻撃してきた相手がいないダメージも対象外です。死ぬと、ためた攻撃をすべて忘れます。
                        """, translatedName())));

        addDetails(lookups);
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.POINTED_DRIPSTONE);
    }
}
