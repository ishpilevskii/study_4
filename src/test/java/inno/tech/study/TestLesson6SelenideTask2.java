package inno.tech.study;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

public class TestLesson6SelenideTask2 {

    private static final String BASE_URL = "http://localhost:8080";
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASSWORD = "secret123";
    private static final Random RANDOM = new Random();

    @BeforeEach
    void setUp() {
        Configuration.browser = "chrome";
        Configuration.timeout = 10000;
        Configuration.baseUrl = BASE_URL;
    }

    @AfterEach
    void tearDown() {
        closeWebDriver();
    }

    @Test
    void testAddItemFromAdmin() {
        String itemName = "ТестовыйТовар-" + RANDOM.nextInt(1, 100);
        String itemPrice = "99";

        open("/admin");

        $("#username").setValue(ADMIN_USER);
        $("#password").setValue(ADMIN_PASSWORD);
        $("button.primary").click();

        $("#n-name").shouldBe(visible).setValue(itemName);
        $("#n-price").setValue(itemPrice);
        $("#add-btn").click();

        open("/");

        $("div.product-card[data-name='" + itemName + "']")
                .shouldBe(visible);
    }

    @Test
    void testAddItemToCart() {
        open("/");

        $("div.product-card[data-name='булка']").shouldBe(visible);
        String idItem = $("div.product-card[data-name='булка']").getAttribute("data-id");

        $("button.btn[data-name='булка']").click();
        $("button.btn-cart").click();

        $("div.cart-item").shouldBe(visible);
        $("#cart-item-" + idItem).shouldBe(visible);
    }

    @Test
    void testIncorrectLogin() {
        open("/admin");

        $("#username").shouldBe(visible).setValue("Fake");
        $("#password").setValue("AnyPassword");
        $("button.primary").click();

        $("div.alert")
                .shouldBe(visible)
                .shouldHave(text("Неверные учетные данные пользователя"));
    }

    @Test
    void testSaveItemsInChart() {
        open("/");

        $("button.btn[data-name='булка']").shouldBe(visible).click();

        $("#cart-count").shouldHave(text("1"));

        refresh();

        $("#cart-count").shouldHave(text("1"));
    }

    @Test
    void testOrderOverLimitShowsAlert() {
        open("/");

        $("button.btn[data-name='Стакан']").shouldBe(visible).click();
        $("button.btn-cart").click();

        $("#makeOrder").shouldBe(visible).click();

        String alertText = confirm();
        assertThat(alertText)
                .as("Должен отображаться JS Alert о превышении лимита")
                .contains("Денег не хватает")
                .contains("превышает лимит 300");
    }
}
