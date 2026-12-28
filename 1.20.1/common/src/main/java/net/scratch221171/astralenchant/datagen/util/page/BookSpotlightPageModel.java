package net.scratch221171.astralenchant.datagen.util.page;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

public class BookSpotlightPageModel extends com.klikli_dev.modonomicon.api.datagen.book.page.BookSpotlightPageModel {
    protected BookSpotlightPageModel() {
        super("", PageText.noCondition());
    }

    public static BookSpotlightPageModel create() {
        return new BookSpotlightPageModel();
    }

    public BookSpotlightPageModel withItem(ItemLike item) {
        this.item = Ingredient.of(item);
        return this;
    }

    public BookSpotlightPageModel withTitle(String title) {
        this.title = PageText.of(title);
        return this;
    }

    public BookSpotlightPageModel withText(String text) {
        this.text = PageText.of(text);
        return this;
    }
}
