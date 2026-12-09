package inno.tech.study.pages;

import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;

public class MainPageAssert extends AbstractAssert<MainPageAssert, MainPage> {

    public MainPageAssert(MainPage actual) {
        super(actual, MainPageAssert.class);
    }

    public MainPageAssert mainTitleIsVisible() {
        actual.getMainTitle().shouldBe(visible);
        return this;
    }

    public MainPageAssert mainTitleHasText(String text) {
        actual.getMainTitle().shouldHave(text(text));
        return this;
    }

    public MainPageAssert adminLinkIsVisible() {
        actual.getAdminLink().shouldBe(visible);
        return this;
    }

    public MainPageAssert openCartButtonIsVisible() {
        actual.getOpenCartButton().shouldBe(visible);
        return this;
    }

    public MainPageAssert cartCountIsVisible() {
        actual.getCartCount().shouldBe(visible);
        return this;
    }

    public MainPageAssert cartCountHasText(String text) {
        actual.getCartCount().shouldHave(text(text));
        return this;
    }

    public MainPageAssert productCardsAreVisible() {
        actual.getProductCards().first().shouldBe(visible);
        return this;
    }

    public MainPageAssert productTitlesAreVisible() {
        actual.getProductTitles().first().shouldBe(visible);
        return this;
    }

    public MainPageAssert productCardIsVisible(String name) {
        actual.productCard(name).shouldBe(visible);
        return this;
    }

    public MainPageAssert productCardHasPrice(String name, String price) {
        actual.productCard(name).shouldHave(attribute("data-price", price));
        return this;
    }

    public MainPageAssert productCardIsNotVisible(String name) {
        actual.getProductCards().filterBy(attribute("data-name", name)).shouldHave(size(0));
        return this;
    }

    public MainPageAssert quantityInputHasText(String productId, String text) {
        actual.quantityInput(productId).shouldHave(value(text));
        return this;
    }

    public MainPageAssert toastIsVisible() {
        actual.toast().shouldBe(visible);
        return this;
    }

    public MainPageAssert toastHasText(String text) {
        actual.toast().shouldBe(visible).shouldHave(text(text));
        return this;
    }

    public MainPageAssert orderAcceptedToastIsVisible() {
        return toastHasText("Заказ принят в обработку!");
    }

    public MainPage page() {
        return actual;
    }
}
