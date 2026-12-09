package inno.tech.study;

import inno.tech.study.pages.AdminLoginPage;
import inno.tech.study.pages.AdminProductsPage;
import inno.tech.study.pages.CartPage;
import inno.tech.study.pages.MainPage;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.codeborne.selenide.Selenide.refresh;

/**
 * Вебинар VI (PageObject): кейсы 2.1–2.4.
 */
@Epic("SmartShop UI")
@Feature("PageObject / Webinar VI")
@DisplayName("UI: кейсы вебинара VI")
public class Webinar6UiTests extends BaseSelenideTest {

    private static final Random RANDOM = new Random();

    private final List<Integer> idsToDelete = new ArrayList<>();
    private MainPage mainPage;
    private AdminLoginPage adminLoginPage;

    @BeforeEach
    void initPages() {
        idsToDelete.clear();
        mainPage = new MainPage();
        adminLoginPage = new AdminLoginPage();
    }

    @AfterEach
    void deleteTestData() {
        for (Integer id : idsToDelete) {
            goodsApi.deleteGood(id);
        }
        idsToDelete.clear();
    }

    @Step("Подготовить товар через API: name={name}, price={price}")
    private int createProductViaApi(String name, double price) {
        int id = goodsApi.createGoodAndGetId(name, price);
        idsToDelete.add(id);
        return id;
    }

    @Step("Найти id товара '{name}' через API")
    private Integer findProductIdByName(String name) {
        Integer id = goodsApi.findGoodIdByName(name);
        goodsApi.check(goodsApi.listGoods()).createdIdIsNotNull(id);
        return id;
    }

    @Test
    @Tag("smoke")
    @DisplayName("2.1 Три единицы товара в корзину и оплата (≤ 300 ₽)")
    void testOrderThreeItemsUnderLimit() {
        String itemName = config.getStarterProductName();
        int unitPrice = Integer.parseInt(config.getStarterProductPrice());
        int qty = 3;
        int expectedTotal = unitPrice * qty;

        mainPage.openPage()
                .check()
                .productCardIsVisible(itemName)
                .page()
                .addToCart(itemName, qty)
                .check()
                .cartCountHasText(String.valueOf(qty))
                .page();

        CartPage cartPage = mainPage.openCart();
        cartPage.check()
                .totalPriceHasText(String.valueOf(expectedTotal))
                .makeOrderButtonIsVisible()
                .page()
                .placeOrder()
                .check()
                .mainTitleHasText("Заказ успешно оформлен!")
                .orderAcceptedToastIsVisible();
    }

    @Test
    @Tag("smoke")
    @DisplayName("2.2 Несколько разных товаров — корректная сумма в корзине")
    void testCartTotalForDifferentItems() {
        String nameA = "PoCartA-" + RANDOM.nextInt(1000, 9999);
        String nameB = "PoCartB-" + RANDOM.nextInt(1000, 9999);
        createProductViaApi(nameA, 40.0);
        createProductViaApi(nameB, 60.0);

        mainPage.openPage()
                .check()
                .productCardIsVisible(nameA)
                .productCardIsVisible(nameB)
                .page()
                .addToCart(nameA)
                .addToCart(nameB);

        mainPage.openCart()
                .check()
                .cartItemsCountIs(2)
                .totalPriceHasText("100");
    }

    @Test
    @Tag("smoke")
    @DisplayName("2.3 Войти в админку, добавить товар, проверить уведомление")
    void testAdminAddProductShowsNotification() {
        String itemName = "PoAdd-" + RANDOM.nextInt(1000, 9999);

        AdminProductsPage adminPage = adminLoginPage.openPage()
                .check()
                .usernameInputIsVisible()
                .passwordInputIsVisible()
                .loginButtonIsVisible()
                .page()
                .login(config.getAdminUsername(), config.getAdminPassword());

        adminPage.check()
                .newNameInputIsVisible()
                .page()
                .addProduct(itemName, "55")
                .check()
                .productAddedToastIsVisible();

        Integer id = findProductIdByName(itemName);
        idsToDelete.add(id);
    }

    @Test
    @DisplayName("2.4 Войти в админку, отредактировать товар, проверить на витрине")
    void testAdminEditProductVisibleOnStorefront() {
        String originalName = "PoEdit-" + RANDOM.nextInt(1000, 9999);
        String updatedName = "PoEdited-" + RANDOM.nextInt(1000, 9999);
        int id = createProductViaApi(originalName, 70.0);

        AdminProductsPage adminPage = adminLoginPage.openPage()
                .login(config.getAdminUsername(), config.getAdminPassword());

        adminPage.check()
                .editNameIsVisible(id)
                .page()
                .editProduct(id, updatedName, "88")
                .check()
                .productUpdatedToastIsVisible(id);

        adminPage.openStorefront();
        refreshPage();

        mainPage.check()
                .productCardIsVisible(updatedName)
                .productCardHasPrice(updatedName, "88")
                .productCardIsNotVisible(originalName);
    }

    @Step("Обновить страницу браузера")
    private void refreshPage() {
        refresh();
    }
}
