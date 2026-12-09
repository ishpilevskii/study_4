package inno.tech.study.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import inno.tech.study.config.ConfigProvider;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.*;

/**
 * PageObject главной страницы со списком товаров (≥ 5 элементов).
 */
public class MainPage {

    private final String storefrontPath = ConfigProvider.CONFIG.getStorefrontPath();
    private final String adminPath = ConfigProvider.CONFIG.getAdminPath();


    private final SelenideElement mainTitle = $("#main-title");
    private final SelenideElement adminLink = $("a[href='/admin'], a[href*='admin']");
    private final SelenideElement openCartButton = $("#open-cart-btn");
    private final SelenideElement cartCount = $("#cart-count");
    private final ElementsCollection productCards = $$("div.product-card");
    private final ElementsCollection productTitles = $$("div.product-card h4");
    private final ElementsCollection addToCartButtons = $$("button.btn[data-name]");

    @Step("Открыть главную страницу витрины")
    public MainPage openPage() {
        open(storefrontPath);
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

    public SelenideElement toastWithText(String text) {
        return $$(".toast").findBy(com.codeborne.selenide.Condition.text(text));
    }

    @Step("Клик по ссылке «Админка»")
    public MainPage clickAdminLink() {
        adminLink.click();
        return this;
    }

    @Step("Клик по кнопке открытия корзины")
    public MainPage clickOpenCart() {
        openCartButton.click();
        return this;
    }

    @Step("Клик «В корзину» для товара '{name}'")
    public MainPage clickAddToCart(String name) {
        addToCartButton(name).click();
        return this;
    }

    @Step("Установить количество {quantity} для товара id={productId}")
    public MainPage setQuantity(String productId, int quantity) {
        quantityInput(productId).setValue(String.valueOf(quantity));
        return this;
    }

    @Step("sendKeys в поле количества id={productId}: '{keys}'")
    public MainPage sendKeysToQuantity(String productId, String keys) {
        quantityInput(productId).sendKeys(keys);
        return this;
    }

    @Step("Установить количество {quantity} для товара '{name}'")
    public MainPage setQuantityByName(String name, int quantity) {
        String id = productCard(name).getAttribute("data-id");
        return setQuantity(id, quantity);
    }

    @Step("Добавить товар '{name}' в корзину")
    public MainPage addToCart(String name) {
        return clickAddToCart(name);
    }

    @Step("Добавить товар '{name}' в корзину в количестве {quantity}")
    public MainPage addToCart(String name, int quantity) {
        setQuantityByName(name, quantity);
        return clickAddToCart(name);
    }

    @Step("Получить id товара '{name}'")
    public String productId(String name) {
        return productCard(name).getAttribute("data-id");
    }

    @Step("Открыть корзину")
    public CartPage openCart() {
        clickOpenCart();
        return new CartPage();
    }

    @Step("Перейти в админку")
    public AdminLoginPage openAdmin() {
        open(adminPath);
        return new AdminLoginPage();
    }

    public MainPageAssert check() {
        return new MainPageAssert(this);
    }
}
