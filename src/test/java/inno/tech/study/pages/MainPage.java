package inno.tech.study.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.*;

public class MainPage {

    private final SelenideElement mainTitle = $("#main-title");
    private final SelenideElement adminLink = $("a[href='/admin'], a[href*='admin']");
    private final SelenideElement openCartButton = $("#open-cart-btn");
    private final SelenideElement cartCount = $("#cart-count");
    private final ElementsCollection productCards = $$("div.product-card");
    private final ElementsCollection productTitles = $$("div.product-card h4");
    private final ElementsCollection addToCartButtons = $$("button.btn[data-name]");

    public MainPage openPage() {
        open("/");
        return this;
    }

    public SelenideElement getMainTitle() {
        return mainTitle;
    }

    public SelenideElement getAdminLink() {
        return adminLink;
    }

    public SelenideElement getOpenCartButton() {
        return openCartButton;
    }

    public SelenideElement getCartCount() {
        return cartCount;
    }

    public ElementsCollection getProductCards() {
        return productCards;
    }

    public ElementsCollection getProductTitles() {
        return productTitles;
    }

    public ElementsCollection getAddToCartButtons() {
        return addToCartButtons;
    }

    public SelenideElement productCard(String name) {
        return $("div.product-card[data-name='" + name + "']");
    }

    public SelenideElement quantityInput(String productId) {
        return $("#q-" + productId);
    }

    public SelenideElement addToCartButton(String name) {
        return $("button.btn[data-name='" + name + "']");
    }

    public SelenideElement toast() {
        return $(".toast");
    }

    public MainPage clickAdminLink() {
        adminLink.click();
        return this;
    }

    public MainPage clickOpenCart() {
        openCartButton.click();
        return this;
    }

    public MainPage clickAddToCart(String name) {
        addToCartButton(name).click();
        return this;
    }

    public MainPage setQuantity(String productId, int quantity) {
        // setValue очищает поле и вводит значение (sendKeys без очистки даёт «13» вместо «3»)
        quantityInput(productId).setValue(String.valueOf(quantity));
        return this;
    }

    public MainPage sendKeysToQuantity(String productId, String keys) {
        quantityInput(productId).sendKeys(keys);
        return this;
    }

    public MainPage setQuantityByName(String name, int quantity) {
        String id = productCard(name).getAttribute("data-id");
        return setQuantity(id, quantity);
    }

    public MainPage addToCart(String name) {
        return clickAddToCart(name);
    }

    public MainPage addToCart(String name, int quantity) {
        setQuantityByName(name, quantity);
        return clickAddToCart(name);
    }

    public String productId(String name) {
        return productCard(name).getAttribute("data-id");
    }

    public CartPage openCart() {
        clickOpenCart();
        return new CartPage();
    }

    public AdminLoginPage openAdmin() {
        open("/admin");
        return new AdminLoginPage();
    }

    public MainPageAssert check() {
        return new MainPageAssert(this);
    }
}
