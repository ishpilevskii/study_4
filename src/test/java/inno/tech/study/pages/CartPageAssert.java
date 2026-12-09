package inno.tech.study.pages;

import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;

public class CartPageAssert extends AbstractAssert<CartPageAssert, CartPage> {

    public CartPageAssert(CartPage actual) {
        super(actual, CartPageAssert.class);
    }

    public CartPageAssert totalPriceIsVisible() {
        actual.getTotalPrice().shouldBe(visible);
        return this;
    }

    public CartPageAssert totalPriceHasText(String text) {
        actual.getTotalPrice().shouldHave(text(text));
        return this;
    }

    public CartPageAssert makeOrderButtonIsVisible() {
        actual.getMakeOrderButton().shouldBe(visible);
        return this;
    }

    public CartPageAssert emptyCartIsVisible() {
        actual.getEmptyCart().shouldBe(visible);
        return this;
    }

    public CartPageAssert emptyCartHasText(String text) {
        actual.getEmptyCart().shouldHave(text(text));
        return this;
    }

    public CartPageAssert cartItemIsVisible(String productId) {
        actual.cartItem(productId).shouldBe(visible);
        return this;
    }

    public CartPageAssert cartItemsCountIs(int expected) {
        actual.getCartItems().shouldHave(size(expected));
        return this;
    }

    public CartPage page() {
        return actual;
    }
}
