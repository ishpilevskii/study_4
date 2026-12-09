package inno.tech.study;

import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.DragAndDropOptions.to;
import static com.codeborne.selenide.Selenide.*;

public class TestLesson7 {

    private static final String BASE_URL = "http://localhost:8080";
    private static final String ITEM_NAME = "булка";

    @BeforeEach
    void setUp() {
        Configuration.browser = "chrome";
        Configuration.timeout = 10000;
        Configuration.baseUrl = BASE_URL;
        open("/");
    }

    @AfterEach
    void tearDown() {
        closeWebDriver();
    }

    @Test
    void testDragAndDropToCart() {
        $("div.product-card[data-name='" + ITEM_NAME + "']").shouldBe(visible);
        String id = $("div.product-card[data-name='" + ITEM_NAME + "']").getAttribute("data-id");

        $("div.product-card[data-name='" + ITEM_NAME + "']")
                .dragAndDrop(to("#open-cart-btn"));

        $("#cart-count").shouldHave(text("1"));
        $("#open-cart-btn").click();
        $("#cart-item-" + id).shouldBe(visible);
    }

    @Test
    void testRemoveItemFromCart() {
        $("div.product-card[data-name='" + ITEM_NAME + "']").shouldBe(visible);
        String id = $("div.product-card[data-name='" + ITEM_NAME + "']").getAttribute("data-id");

        $("button.btn[data-name='" + ITEM_NAME + "']").click();
        $("#cart-count").shouldHave(text("1"));

        $("#open-cart-btn").click();
        $("#cart-item-" + id).shouldBe(visible);

        $("button[data-action='remove']").click();

        $("#empty-cart").shouldBe(visible).shouldHave(text("Пусто"));
        $("#cart-count").shouldHave(text("0"));
    }
}
