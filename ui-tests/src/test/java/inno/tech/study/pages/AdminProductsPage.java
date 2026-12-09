package inno.tech.study.pages;

import com.codeborne.selenide.SelenideElement;
import inno.tech.study.config.ConfigProvider;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class AdminProductsPage {

    private final SelenideElement newNameInput = $("#n-name");
    private final SelenideElement newPriceInput = $("#n-price");
    private final SelenideElement addButton = $("#add-btn");
    private final SelenideElement toast = $(".toast");

    public SelenideElement getNewNameInput() {
        return newNameInput;
    }

    public SelenideElement getNewPriceInput() {
        return newPriceInput;
    }

    public SelenideElement getAddButton() {
        return addButton;
    }

    public SelenideElement getToast() {
        return toast;
    }

    public SelenideElement editNameInput(int id) {
        return $("#nm-" + id);
    }

    public SelenideElement editPriceInput(int id) {
        return $("#pr-" + id);
    }

    public SelenideElement updateButton(int id) {
        return $("button.btn-upd[data-id='" + id + "']");
    }

    @Step("Ввести имя нового товара '{name}'")
    public AdminProductsPage setNewName(String name) {
        newNameInput.clear();
        newNameInput.sendKeys(name);
        return this;
    }

    @Step("Ввести цену нового товара '{price}'")
    public AdminProductsPage setNewPrice(String price) {
        newPriceInput.clear();
        newPriceInput.sendKeys(price);
        return this;
    }

    @Step("Клик «Добавить» товар")
    public AdminProductsPage clickAdd() {
        addButton.click();
        return this;
    }

    @Step("Добавить товар '{name}' по цене '{price}'")
    public AdminProductsPage addProduct(String name, String price) {
        setNewName(name);
        setNewPrice(price);
        return clickAdd();
    }

    @Step("Ввести новое имя '{name}' для товара id={id}")
    public AdminProductsPage setEditName(int id, String name) {
        editNameInput(id).clear();
        editNameInput(id).sendKeys(name);
        return this;
    }

    @Step("Ввести новую цену '{price}' для товара id={id}")
    public AdminProductsPage setEditPrice(int id, String price) {
        editPriceInput(id).clear();
        editPriceInput(id).sendKeys(price);
        return this;
    }

    @Step("Клик «Обновить» для товара id={id}")
    public AdminProductsPage clickUpdate(int id) {
        updateButton(id).click();
        return this;
    }

    @Step("Отредактировать товар id={id}: name={name}, price={price}")
    public AdminProductsPage editProduct(int id, String name, String price) {
        setEditName(id, name);
        setEditPrice(id, price);
        return clickUpdate(id);
    }

    @Step("Открыть витрину из админки")
    public MainPage openStorefront() {
        open(ConfigProvider.CONFIG.getStorefrontPath());
        return new MainPage();
    }

    public AdminProductsPageAssert check() {
        return new AdminProductsPageAssert(this);
    }
}
