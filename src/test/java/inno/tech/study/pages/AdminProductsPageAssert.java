package inno.tech.study.pages;

import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;

public class AdminProductsPageAssert extends AbstractAssert<AdminProductsPageAssert, AdminProductsPage> {

    public AdminProductsPageAssert(AdminProductsPage actual) {
        super(actual, AdminProductsPageAssert.class);
    }

    public AdminProductsPageAssert newNameInputIsVisible() {
        actual.getNewNameInput().shouldBe(visible);
        return this;
    }

    public AdminProductsPageAssert newPriceInputIsVisible() {
        actual.getNewPriceInput().shouldBe(visible);
        return this;
    }

    public AdminProductsPageAssert addButtonIsVisible() {
        actual.getAddButton().shouldBe(visible);
        return this;
    }

    public AdminProductsPageAssert newNameHasText(String text) {
        actual.getNewNameInput().shouldHave(value(text));
        return this;
    }

    public AdminProductsPageAssert newPriceHasText(String text) {
        actual.getNewPriceInput().shouldHave(value(text));
        return this;
    }

    public AdminProductsPageAssert editNameIsVisible(int id) {
        actual.editNameInput(id).shouldBe(visible);
        return this;
    }

    public AdminProductsPageAssert editNameHasText(int id, String text) {
        actual.editNameInput(id).shouldHave(value(text));
        return this;
    }

    public AdminProductsPageAssert editPriceHasText(int id, String text) {
        actual.editPriceInput(id).shouldHave(value(text));
        return this;
    }

    public AdminProductsPageAssert toastIsVisible() {
        actual.getToast().shouldBe(visible);
        return this;
    }

    public AdminProductsPageAssert toastHasText(String text) {
        actual.getToast().shouldBe(visible).shouldHave(text(text));
        return this;
    }

    public AdminProductsPageAssert productAddedToastIsVisible() {
        return toastHasText("Товар успешно добавлен!");
    }

    public AdminProductsPageAssert productUpdatedToastIsVisible(int id) {
        return toastHasText("Товар #" + id + " обновлен");
    }

    public AdminProductsPage page() {
        return actual;
    }
}
