package net.scratch221171.astralenchant.datagen.guide.content;

import com.klikli_dev.modonomicon.api.datagen.BookProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookCategoryModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import net.minecraft.world.item.Items;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.datagen.guide.content.enchantments.*;
import net.scratch221171.astralenchant.datagen.util.AECategoryProvider;

public class EnchantmentCategory extends AECategoryProvider {

    public static final String CATEGORY_ID = "enchantment";

    public EnchantmentCategory(BookProvider parent) {
        super(parent, CATEGORY_ID);
    }

    @Override
    protected String[] generateEntryMap() {
        // この版のModonomiconには索引表示が無い
        return new String[] {"a_b_c_d_e_f", "", "g_h_i_j_k_l", "", "m_n_o_p_q_r", "", "s_t_u_v"};
    }

    @Override
    protected void generateEntries() {
        add(new NullificationEntry(this).generate('a'));
        add(new LastStandEntry(this).generate('b'));
        add(new EssenceOfEnchantmentEntry(this).generate('c'));
        add(new ResilienceEntry(this).generate('d'));
        add(new FeatherTouchEntry(this).generate('e'));
        add(new AffinityEntry(this).generate('f'));
        add(new EndlessAppetiteEntry(this).generate('g'));
        add(new DexterityEntry(this).generate('h'));
        add(new OverloadEntry(this).generate('i'));
        add(new ExpanseEntry(this).generate('j'));
        add(new ReactiveArmorEntry(this).generate('k'));
        add(new MysticRemnantsEntry(this).generate('l'));
        add(new CurseOfIgnoranceEntry(this).generate('m'));
        add(new CurseOfEnchantmentEntry(this).generate('n'));
        add(new DistortionEntry(this).generate('o'));
        add(new OverMendingEntry(this).generate('p'));
        add(new AlmightyEntry(this).generate('q'));
        add(new CurseOfIntangibilityEntry(this).generate('r'));
        add(new ReprisalEntry(this).generate('s'));
        add(new RenownEntry(this).generate('t'));
        add(new EngineeringEntry(this).generate('u'));
        add(new ElectrificationEntry(this).generate('v'));
    }

    @Override
    protected BookCategoryModel wrappedAdditionalSetup(BookCategoryModel category) {
        return category.withBackgroundParallaxLayer(ModUtils.loc("textures/gui/guide/parchment/parchment.png"));
    }

    @Override
    protected String categoryName() {
        return "Enchantments";
    }

    @Override
    protected String categoryNameJa() {
        return "エンチャント";
    }

    @Override
    protected BookIconModel categoryIcon() {
        return BookIconModel.create(Items.ENCHANTING_TABLE);
    }
}
