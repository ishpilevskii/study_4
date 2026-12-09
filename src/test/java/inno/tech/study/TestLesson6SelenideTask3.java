package inno.tech.study;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class TestLesson6SelenideTask3 extends BaseSelenideTest {

    private static final Random RANDOM = new Random();

    private final List<Integer> idsToDelete = new ArrayList<>();

    private record ProductRequest(String name, Double price) {
    }

    @BeforeEach
    void clearIds() {
        idsToDelete.clear();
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

    private void loginToAdmin() {
        open("/admin");
        $("#username").shouldBe(visible).setValue(config.getAdminUsername());
        $("#password").setValue(config.getAdminPassword());
        $("button.primary").click();
        $("#n-name").shouldBe(visible);
    }

    @Test
    void testOrderThreeItemsUnderLimit() {
        open("/");

        String itemName = config.getStarterProductName();
        int unitPrice = Integer.parseInt(config.getStarterProductPrice());
        int qty = 3;
        int expectedTotal = unitPrice * qty;

        $("div.product-card[data-name='" + itemName + "']").shouldBe(visible);
        String id = $("div.product-card[data-name='" + itemName + "']").getAttribute("data-id");

        $("#q-" + id).setValue(String.valueOf(qty));
        $("button.btn[data-name='" + itemName + "']").click();
        $("#cart-count").shouldHave(text(String.valueOf(qty)));

        $("button.btn-cart").click();
        $("#total-price").shouldHave(text(String.valueOf(expectedTotal)));
        $("#makeOrder").shouldBe(visible).click();

        $("#main-title").shouldHave(text("Заказ успешно оформлен!"));
        $$(".toast").findBy(text("Заказ принят в обработку!")).shouldBe(visible);
    }

    @Test
    void testCartTotalForDifferentItems() {
        String nameA = "ApiCartA-" + RANDOM.nextInt(1000, 9999);
        String nameB = "ApiCartB-" + RANDOM.nextInt(1000, 9999);
        createProductViaApi(nameA, 40.0);
        createProductViaApi(nameB, 60.0);

        open("/");

        $("div.product-card[data-name='" + nameA + "']").shouldBe(visible);
        $("button.btn[data-name='" + nameA + "']").click();
        $("button.btn[data-name='" + nameB + "']").click();

        $("button.btn-cart").click();
        $("#total-price").shouldHave(text("100"));
        $$("div.cart-item").shouldHave(size(2));
    }

    @Test
    void testAdminAddProductShowsNotification() {
        String itemName = "AdminAdd-" + RANDOM.nextInt(1000, 9999);

        loginToAdmin();

        $("#n-name").setValue(itemName);
        $("#n-price").setValue("55");
        $("#add-btn").click();

        $(".toast").shouldBe(visible).shouldHave(text("Товар успешно добавлен!"));

        Integer id = given()
                .baseUri(config.getApiUrl())
                .queryParam("size", 100)
                .when()
                .get("/goods/list")
                .then()
                .statusCode(200)
                .extract()
                .path("goods.find { it.name == '" + itemName + "' }.id");
        assertThat(id).as("Созданный в админке товар должен быть в списке API").isNotNull();
        idsToDelete.add(id);
    }

    @Test
    void testAdminEditProductVisibleOnStorefront() {
        String originalName = "ToEdit-" + RANDOM.nextInt(1000, 9999);
        String updatedName = "Edited-" + RANDOM.nextInt(1000, 9999);
        int id = createProductViaApi(originalName, 70.0);

        loginToAdmin();

        $("#nm-" + id).shouldBe(visible).setValue(updatedName);
        $("#pr-" + id).setValue("88");
        $("button.btn-upd[data-id='" + id + "']").click();

        $(".toast").shouldBe(visible).shouldHave(text("Товар #" + id + " обновлен"));

        open("/");
        refresh();

        $("div.product-card[data-name='" + updatedName + "']")
                .shouldBe(visible)
                .shouldHave(attribute("data-price", "88"));
        $$("div.product-card[data-name='" + originalName + "']").shouldHave(size(0));
    }
}
