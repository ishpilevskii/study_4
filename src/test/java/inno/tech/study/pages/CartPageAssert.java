package inno.tech.study.pages;

import io.qameta.allure.Step;
import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;

public class CartPageAssert extends AbstractAssert<CartPageAssert, CartPage> {

    public CartPageAssert(CartPage actual) {
        super(actual, CartPageAssert.class);
    }

    @Step("UI: итоговая цена видна")
    public CartPageAssert totalPriceIsVisible() {
        actual.getTotalPrice().shouldBe(visible);
        return this;
    }

    @Step("UI: итоговая цена = '{text}'")
    public CartPageAssert totalPriceHasText(String text) {
        actual.getTotalPrice().shouldHave(text(text));
        return this;
    }

    @Step("UI: кнопка «Оформить заказ» видна")
    public CartPageAssert makeOrderButtonIsVisible() {
        actual.getMakeOrderButton().shouldBe(visible);
        return this;
    }

    @Step("UI: пустая корзина видна")
    public CartPageAssert emptyCartIsVisible() {
        actual.getEmptyCart().shouldBe(visible);
        return this;
    }

    @Step("UI: пустая корзина содержит текст '{text}'")
    public CartPageAssert emptyCartHasText(String text) {
        actual.getEmptyCart().shouldHave(text(text));
        return this;
    }

    @Step("UI: позиция корзины id={productId} видна")
    public CartPageAssert cartItemIsVisible(String productId) {
        actual.cartItem(productId).shouldBe(visible);
        return this;
    }

    @Step("UI: в корзине {expected} позиций")
    public CartPageAssert cartItemsCountIs(int expected) {
        actual.getCartItems().shouldHave(size(expected));
        return this;
    }

    public CartPage page() {
        return actual;
    }
}
