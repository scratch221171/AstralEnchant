package net.scratch221171.astralenchant.datagen.util.page;

import net.minecraft.resources.ResourceLocation;

public class BookCraftingRecipePageModel
        extends com.klikli_dev.modonomicon.api.datagen.book.page.BookCraftingRecipePageModel {
    protected BookCraftingRecipePageModel() {
        super("", PageText.noCondition());
    }

    public static BookCraftingRecipePageModel create() {
        return new BookCraftingRecipePageModel();
    }

    public BookCraftingRecipePageModel withRecipeId1(ResourceLocation id) {
        this.recipeId1 = id.toString();
        return this;
    }

    public BookCraftingRecipePageModel withText(String text) {
        this.text = PageText.of(text);
        return this;
    }
}
