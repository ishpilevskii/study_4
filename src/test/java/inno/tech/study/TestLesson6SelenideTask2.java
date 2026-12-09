package inno.tech.study;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;

public class TestLesson6SelenideTask2 extends BaseSelenideTest {

    private static final Random RANDOM = new Random();

    @Test
    void testAddItemFromAdmin() {
        String itemName = "ТестовыйТовар-" + RANDOM.nextInt(1, 100);
        String itemPrice = config.getStarterProductPrice();

        open("/admin");

        $("#username").setValue(config.getAdminUsername());
        $("#password").setValue(config.getAdminPassword());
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

        String itemName = config.getStarterProductName();
        $("div.product-card[data-name='" + itemName + "']").shouldBe(visible);
        String idItem = $("div.product-card[data-name='" + itemName + "']").getAttribute("data-id");

        $("button.btn[data-name='" + itemName + "']").click();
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

        String itemName = config.getStarterProductName();
        $("button.btn[data-name='" + itemName + "']").shouldBe(visible).click();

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
