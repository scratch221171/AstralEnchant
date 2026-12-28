package net.scratch221171.astralenchant.datagen.util.page;

import com.klikli_dev.modonomicon.api.datagen.book.BookTextHolderModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookConditionModel;
import com.klikli_dev.modonomicon.api.datagen.book.condition.BookNoneConditionModel;

/** 1.21版と同じように、ページを作ったあとから値を設定できるようにするための補助。 */
final class PageText {
    static BookConditionModel noCondition() {
        return new BookNoneConditionModel();
    }

    static BookTextHolderModel of(String text) {
        return new BookTextHolderModel(text);
    }

    private PageText() {}
}
