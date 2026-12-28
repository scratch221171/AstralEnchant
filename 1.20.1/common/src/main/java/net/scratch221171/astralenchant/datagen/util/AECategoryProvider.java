package net.scratch221171.astralenchant.datagen.util;

import com.klikli_dev.modonomicon.api.datagen.BookProvider;
import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import com.klikli_dev.modonomicon.api.datagen.book.BookCategoryModel;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import net.minecraft.world.phys.Vec2;

public abstract class AECategoryProvider extends CategoryProvider {
    protected static final String JA_JP = "ja_jp";

    public AECategoryProvider(BookProvider parent, String categoryId) {
        super(parent, categoryId);
    }

    protected abstract String categoryName();

    protected abstract BookIconModel categoryIcon();

    protected String categoryNameJa() {
        return "";
    }

    @Override
    protected final BookCategoryModel generateCategory() {
        lang().add(context().categoryName(), categoryName());
        lang(JA_JP).add(context().categoryName(), categoryNameJa());
        return wrappedAdditionalSetup(
                BookCategoryModel.create(modLoc(categoryId()), context().categoryName())
                        .withIcon(categoryIcon()));
    }

    protected BookCategoryModel wrappedAdditionalSetup(BookCategoryModel category) {
        return category;
    }

    /** エントリの配置図から座標を引く。EntryProviderからはentryMap()を呼べないため公開している。 */
    Vec2 locationOf(char location) {
        return entryMap().get(location);
    }
}
