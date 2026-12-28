package net.scratch221171.astralenchant.datagen.util.page;

public class BookTextPageModel extends com.klikli_dev.modonomicon.api.datagen.book.page.BookTextPageModel {
    protected BookTextPageModel() {
        super("", PageText.noCondition());
    }

    public static BookTextPageModel create() {
        return new BookTextPageModel();
    }

    public BookTextPageModel withTitle(String title) {
        this.title = PageText.of(title);
        return this;
    }

    public BookTextPageModel withText(String text) {
        this.text = PageText.of(text);
        return this;
    }
}
