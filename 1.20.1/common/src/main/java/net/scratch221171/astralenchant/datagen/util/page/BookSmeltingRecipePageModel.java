package net.scratch221171.astralenchant.datagen.util.page;

import net.minecraft.resources.ResourceLocation;

public class BookSmeltingRecipePageModel
        extends com.klikli_dev.modonomicon.api.datagen.book.page.BookSmeltingRecipePageModel {
    protected BookSmeltingRecipePageModel() {
        super("", PageText.noCondition());
    }

    public static BookSmeltingRecipePageModel create() {
        return new BookSmeltingRecipePageModel();
    }

    public BookSmeltingRecipePageModel withRecipeId1(ResourceLocation id) {
        this.recipeId1 = id.toString();
        return this;
    }

    public BookSmeltingRecipePageModel withText(String text) {
        this.text = PageText.of(text);
        return this;
    }
}
