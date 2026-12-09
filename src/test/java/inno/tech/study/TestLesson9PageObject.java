package inno.tech.study;

import inno.tech.study.pages.AdminLoginPage;
import inno.tech.study.pages.AdminProductsPage;
import inno.tech.study.pages.CartPage;
import inno.tech.study.pages.MainPage;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.codeborne.selenide.Selenide.refresh;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class TestLesson9PageObject extends BaseSelenideTest {

    private static final Random RANDOM = new Random();

    private final List<Integer> idsToDelete = new ArrayList<>();
    private MainPage mainPage;
    private AdminLoginPage adminLoginPage;

    private record ProductRequest(String name, Double price) {
    }

    @BeforeEach
    void initPages() {
        idsToDelete.clear();
        mainPage = new MainPage();
        adminLoginPage = new AdminLoginPage();
    }

    @AfterEach
    void deleteTestData() {
        for (Integer id : idsToDelete) {
            given()
                    .baseUri(config.getApiUrl())
                    .auth().basic(config.getAdminUsername(), config.getAdminPassword())
                    .when()
                    .delete("/goods/" + id);
        }
        idsToDelete.clear();
    }

    private int createProductViaApi(String name, double price) {
        Integer id = given()
                .baseUri(config.getApiUrl())
                .auth().basic(config.getAdminUsername(), config.getAdminPassword())
                .contentType(ContentType.JSON)
                .body(new ProductRequest(name, price))
                .when()
                .post("/goods/add")
                .then()
                .statusCode(200)
                .extract()
                .path("data.id");

        assertThat(id).as("API должен вернуть id товара").isNotNull();
        idsToDelete.add(id);
        return id;
    }

    private Integer findProductIdByName(String name) {
        return given()
                .baseUri(config.getApiUrl())
                .queryParam("size", 100)
                .when()
                .get("/goods/list")
                .then()
                .statusCode(200)
                .extract()
                .path("goods.find { it.name == '" + name + "' }.id");
    }

    @Test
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
        assertThat(id).as("Созданный в админке товар должен быть в списке API").isNotNull();
        idsToDelete.add(id);
    }

    @Test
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
        refresh();

        mainPage.check()
                .productCardIsVisible(updatedName)
                .productCardHasPrice(updatedName, "88")
                .productCardIsNotVisible(originalName);
    }
}
