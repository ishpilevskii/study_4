package inno.tech.study.pages;

import io.qameta.allure.Step;
import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;

public class AdminProductsPageAssert extends AbstractAssert<AdminProductsPageAssert, AdminProductsPage> {

    public AdminProductsPageAssert(AdminProductsPage actual) {
        super(actual, AdminProductsPageAssert.class);
    }

    @Step("UI: поле имени нового товара видно")
    public AdminProductsPageAssert newNameInputIsVisible() {
        actual.getNewNameInput().shouldBe(visible);
        return this;
    }

    @Step("UI: поле цены нового товара видно")
    public AdminProductsPageAssert newPriceInputIsVisible() {
        actual.getNewPriceInput().shouldBe(visible);
        return this;
    }

    @Step("UI: кнопка добавления товара видна")
    public AdminProductsPageAssert addButtonIsVisible() {
        actual.getAddButton().shouldBe(visible);
        return this;
    }

    @Step("UI: поле имени нового товара содержит '{text}'")
    public AdminProductsPageAssert newNameHasText(String text) {
        actual.getNewNameInput().shouldHave(value(text));
        return this;
    }

    @Step("UI: поле цены нового товара содержит '{text}'")
    public AdminProductsPageAssert newPriceHasText(String text) {
        actual.getNewPriceInput().shouldHave(value(text));
        return this;
    }

    @Step("UI: поле редактирования имени id={id} видно")
    public AdminProductsPageAssert editNameIsVisible(int id) {
        actual.editNameInput(id).shouldBe(visible);
        return this;
    }

    @Step("UI: поле редактирования имени id={id} содержит '{text}'")
    public AdminProductsPageAssert editNameHasText(int id, String text) {
        actual.editNameInput(id).shouldHave(value(text));
        return this;
    }

    @Step("UI: поле редактирования цены id={id} содержит '{text}'")
    public AdminProductsPageAssert editPriceHasText(int id, String text) {
        actual.editPriceInput(id).shouldHave(value(text));
        return this;
    }

    @Step("UI: toast в админке виден")
    public AdminProductsPageAssert toastIsVisible() {
        actual.getToast().shouldBe(visible);
        return this;
    }

    @Step("UI: toast в админке содержит '{text}'")
    public AdminProductsPageAssert toastHasText(String text) {
        actual.getToast().shouldBe(visible).shouldHave(text(text));
        return this;
    }

    @Step("UI: уведомление «Товар успешно добавлен!»")
    public AdminProductsPageAssert productAddedToastIsVisible() {
        return toastHasText("Товар успешно добавлен!");
    }

    @Step("UI: уведомление об обновлении товара #{id}")
    public AdminProductsPageAssert productUpdatedToastIsVisible(int id) {
        return toastHasText("Товар #" + id + " обновлен");
    }

    public AdminProductsPage page() {
        return actual;
    }
}
