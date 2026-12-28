package net.scratch221171.astralenchant.datagen.util;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookEntryModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.scratch221171.astralenchant.ModUtils;
import net.scratch221171.astralenchant.common.init.AEEnchantments;
import net.scratch221171.astralenchant.common.util.CommonUtil;
import net.scratch221171.astralenchant.datagen.util.page.BookCraftingRecipePageModel;

public abstract class EnchantmentEntry extends AEEntryProvider {
    public EnchantmentEntry(CategoryProvider parent) {
        super(parent);
    }

    protected abstract String id();

    protected abstract ResourceKey<Enchantment> key();

    protected String translatedName() {
        return "<t>" + CommonUtil.getLangKey(key()) + "<t>";
    }

    protected String translatedName(ResourceKey<Enchantment> key) {
        return "<t>" + CommonUtil.getLangKey(key) + "<t>";
    }

    /** バニラのエンチャント用 */
    protected String translatedName(Enchantment enchantment) {
        return "<t>" + enchantment.getDescriptionId() + "<t>";
    }

    protected void addDetails() {
        var definition = AEEnchantments.getDefinition(key());
        var effects = definition.attributeEffects();

        String detailEn = """
                **[Max Level]**   \s
                {0}   \s
                **[Anvil Cost]**   \s
                {1}   \s
                **[Supported Items]**   \s
                {2}   \s
                **[Slot]**   \s
                {3}""";
        String detailJa = """
                **[最大レベル]**   \s
                {0}   \s
                **[金床コスト]**   \s
                {1}   \s
                **[対応アイテム]**   \s
                {2}   \s
                **[スロット]**   \s
                {3}""";
        if (!effects.isEmpty()) {
            detailEn += "   \s\n**[Attribute Effects]**   \s\n{4}";
            detailJa += "   \s\n**[属性効果]**   \s\n{4}";
        }
        String en = detailEn + "\n";
        String ja = detailJa + "\n";

        page("detail", () -> BookCraftingRecipePageModel.create()
                .withRecipeId1(ModUtils.loc("enchanted_book_" + id()))
                .withText(pageText(
                        en,
                        ja,
                        definition.maxLevel(),
                        definition.anvilCost(),
                        definition.target().displayName(),
                        definition.slots().displayName(),
                        formatAttributeEffects(effects))));
    }

    private static String formatAttributeEffects(List<AEEnchantments.AttributeEffect> effects) {
        var sb = new StringBuilder();
        for (var effect : effects) {
            sb.append("<t>")
                    .append(CommonUtil.getLangKey("attribute", effect.attribute()))
                    .append("<t>:")
                    .append(effect.amountText())
                    .append("\n");
        }
        return sb.toString();
    }

    @Override
    protected BookEntryModel wrappedAdditionalSetup(BookEntryModel entry) {
        useExistingNameKey(CommonUtil.getLangKey(key()));
        useExistingDescKey(CommonUtil.getDescLangKey(key()));
        return entry;
    }

    @Override
    protected String entryName() {
        return id().replace('_', ' ');
    }

    @Override
    protected BookIconModel entryIcon() {
        return BookIconModel.create(Items.ENCHANTED_BOOK);
    }

    @Override
    protected String entryId() {
        return id();
    }
}
