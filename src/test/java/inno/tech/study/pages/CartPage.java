package inno.tech.study.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class CartPage {

    private final SelenideElement totalPrice = $("#total-price");
    private final SelenideElement makeOrderButton = $("#makeOrder");
    private final SelenideElement emptyCart = $("#empty-cart");
    private final ElementsCollection cartItems = $$("div.cart-item");

    public SelenideElement getTotalPrice() {
        return totalPrice;
    }

    public SelenideElement getMakeOrderButton() {
        return makeOrderButton;
    }

    public SelenideElement getEmptyCart() {
        return emptyCart;
    }

    public ElementsCollection getCartItems() {
        return cartItems;
    }

    public SelenideElement cartItem(String productId) {
        return $("#cart-item-" + productId);
    }

    public SelenideElement removeButton() {
        return $("button[data-action='remove']");
    }

    public CartPage clickMakeOrder() {
        makeOrderButton.click();
        return this;
    }

    public CartPage clickRemove() {
        removeButton().click();
        return this;
    }

    public MainPage placeOrder() {
        clickMakeOrder();
        return new MainPage();
    }

    public CartPageAssert check() {
        return new CartPageAssert(this);
    }
}
