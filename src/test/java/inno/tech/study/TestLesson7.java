package inno.tech.study;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.DragAndDropOptions.to;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

public class TestLesson7 extends BaseSelenideTest {

    private String itemName;

    @BeforeEach
    void openStore() {
        itemName = config.getStarterProductName();
        open("/");
    }

    @Test
    void testDragAndDropToCart() {
        $("div.product-card[data-name='" + itemName + "']").shouldBe(visible);
        String id = $("div.product-card[data-name='" + itemName + "']").getAttribute("data-id");

        $("div.product-card[data-name='" + itemName + "']")
                .dragAndDrop(to("#open-cart-btn"));

        $("#cart-count").shouldHave(text("1"));
        $("#open-cart-btn").click();
        $("#cart-item-" + id).shouldBe(visible);
    }

    @Test
    void testRemoveItemFromCart() {
        $("div.product-card[data-name='" + itemName + "']").shouldBe(visible);
        String id = $("div.product-card[data-name='" + itemName + "']").getAttribute("data-id");

        $("button.btn[data-name='" + itemName + "']").click();
        $("#cart-count").shouldHave(text("1"));

        $("#open-cart-btn").click();
        $("#cart-item-" + id).shouldBe(visible);

        $("button[data-action='remove']").click();

        $("#empty-cart").shouldBe(visible).shouldHave(text("Пусто"));
        $$("#cart-item-" + id).shouldHave(size(0));
        $("#cart-count").shouldHave(text("0"));
    }
}
