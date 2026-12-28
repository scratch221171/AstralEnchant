package net.scratch221171.astralenchant.datagen.util.page;

public class BookEntityPageModel extends com.klikli_dev.modonomicon.api.datagen.book.page.BookEntityPageModel {
    protected BookEntityPageModel() {
        super("", PageText.noCondition());
    }

    public static BookEntityPageModel create() {
        return new BookEntityPageModel();
    }

    public BookEntityPageModel withEntityId(String id) {
        this.entityId = id;
        return this;
    }

    public BookEntityPageModel withText(String text) {
        this.text = PageText.of(text);
        return this;
    }
}
