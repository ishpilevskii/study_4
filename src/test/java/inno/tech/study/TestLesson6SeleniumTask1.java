package inno.tech.study;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

public class TestLesson6SeleniumTask1 {

    private static final String BASE_URL = "http://localhost:8080";
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASSWORD = "secret123";

    private ChromeDriver driver;
    private static final Random RANDOM = new Random();
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    void testAddItemFromAdmin() {
        String itemName = "ТестовыйТовар-" + RANDOM.nextInt(1, 100);
        String itemPrice = "99";

        driver.get(BASE_URL + "/admin");

        driver.findElement(By.cssSelector("#username")).sendKeys(ADMIN_USER);
        driver.findElement(By.cssSelector("#password")).sendKeys(ADMIN_PASSWORD);
        driver.findElement(By.cssSelector("button.primary")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#n-name")));

        driver.findElement(By.cssSelector("#n-name")).sendKeys(itemName);
        driver.findElement(By.cssSelector("#n-price")).sendKeys(itemPrice);
        driver.findElement(By.cssSelector("#add-btn")).click();

        driver.get(BASE_URL + "/");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.product-card[data-name='" + itemName + "']")));

        WebElement myItem = driver.findElement(By.cssSelector("div.product-card[data-name='" + itemName + "']"));

        assertThat(myItem.isDisplayed()).as("Товар '%s' должен отображаться на витрине", itemName).isTrue();
    }

    @Test
    void testAddItemToCart() {
        driver.get(BASE_URL + "/");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.product-card[data-name='булка']")));

        WebElement testItem = driver.findElement(By.cssSelector("div.product-card[data-name='булка']"));
        String idItem = testItem.getAttribute("data-id");

        driver.findElement(By.cssSelector("button.btn[data-name='булка']")).click();
        driver.findElement(By.cssSelector("button.btn-cart")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.cart-item")));

        WebElement itemInCart = driver.findElement(By.cssSelector("div.cart-item"));
        assertThat(itemInCart.getAttribute("id")).as("Товар не добавлен в корзину").isEqualTo("cart-item-" + idItem);
    }

    @Test
    void testIncorrectLogin() {
        driver.get(BASE_URL + "/admin");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#username")));
        driver.findElement(By.cssSelector("#username")).sendKeys("Fake");
        driver.findElement(By.cssSelector("#password")).sendKeys("AnyPassword");
        driver.findElement(By.cssSelector("button.primary")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div.alert")));

        assertThat(driver.findElement(By.cssSelector("div.alert")).isDisplayed()).as("Сообщение неверное пароля не отобразидась").isTrue();
        assertThat(driver.findElement(By.cssSelector("div.alert")).getText()).as("Не ожиданный текст ошибки").isEqualTo("Неверные учетные данные пользователя");

    }

    @Test
    void testSaveItemsInChart() {
        driver.get(BASE_URL + "/");

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("button.btn[data-name='булка']")));

        driver.findElement(By.cssSelector("button.btn[data-name='булка']")).click();

        assertThat(driver.findElement(By.cssSelector("#cart-count")).getText()).as("В корзине должен быть один товар").isEqualTo("1");

        driver.navigate().refresh();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#cart-count")));
        assertThat(driver.findElement(By.cssSelector("#cart-count")).getText()).as("В корзине должен быть один товар после обновления").isEqualTo("1");

    }

}
