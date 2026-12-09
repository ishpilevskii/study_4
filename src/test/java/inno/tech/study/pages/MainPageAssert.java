package inno.tech.study.pages;

import io.qameta.allure.Step;
import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;

public class MainPageAssert extends AbstractAssert<MainPageAssert, MainPage> {

    public MainPageAssert(MainPage actual) {
        super(actual, MainPageAssert.class);
    }

    @Step("UI: заголовок главной страницы виден")
    public MainPageAssert mainTitleIsVisible() {
        actual.getMainTitle().shouldBe(visible);
        return this;
    }

    @Step("UI: заголовок содержит текст '{text}'")
    public MainPageAssert mainTitleHasText(String text) {
        actual.getMainTitle().shouldHave(text(text));
        return this;
    }

    @Step("UI: ссылка «Админка» видна")
    public MainPageAssert adminLinkIsVisible() {
        actual.getAdminLink().shouldBe(visible);
        return this;
    }

    @Step("UI: кнопка корзины видна")
    public MainPageAssert openCartButtonIsVisible() {
        actual.getOpenCartButton().shouldBe(visible);
        return this;
    }

    @Step("UI: счётчик корзины виден")
    public MainPageAssert cartCountIsVisible() {
        actual.getCartCount().shouldBe(visible);
        return this;
    }

    @Step("UI: счётчик корзины = '{text}'")
    public MainPageAssert cartCountHasText(String text) {
        actual.getCartCount().shouldHave(text(text));
        return this;
    }

    @Step("UI: карточки товаров видны")
    public MainPageAssert productCardsAreVisible() {
        actual.getProductCards().first().shouldBe(visible);
        return this;
    }

    @Step("UI: названия товаров видны")
    public MainPageAssert productTitlesAreVisible() {
        actual.getProductTitles().first().shouldBe(visible);
        return this;
    }

    @Step("UI: карточка товара '{name}' видна")
    public MainPageAssert productCardIsVisible(String name) {
        actual.productCard(name).shouldBe(visible);
        return this;
    }

    @Step("UI: карточка '{name}' имеет цену '{price}'")
    public MainPageAssert productCardHasPrice(String name, String price) {
        actual.productCard(name).shouldHave(attribute("data-price", price));
        return this;
    }

    @Step("UI: карточка товара '{name}' отсутствует")
    public MainPageAssert productCardIsNotVisible(String name) {
        actual.getProductCards().filterBy(attribute("data-name", name)).shouldHave(size(0));
        return this;
    }

    @Step("UI: поле количества id={productId} содержит '{text}'")
    public MainPageAssert quantityInputHasText(String productId, String text) {
        actual.quantityInput(productId).shouldHave(value(text));
        return this;
    }

    @Step("UI: toast виден")
    public MainPageAssert toastIsVisible() {
        actual.toast().shouldBe(visible);
        return this;
    }

    @Step("UI: toast содержит текст '{text}'")
    public MainPageAssert toastHasText(String text) {
        actual.toastWithText(text).shouldBe(visible);
        return this;
    }

    @Step("UI: уведомление «Заказ принят в обработку!»")
    public MainPageAssert orderAcceptedToastIsVisible() {
        return toastHasText("Заказ принят в обработку!");
    }

    public MainPage page() {
        return actual;
    }
}
