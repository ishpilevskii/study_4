package inno.tech.study;

import com.codeborne.selenide.Configuration;
import inno.tech.study.config.ConfigProvider;
import inno.tech.study.config.ProjectConfig;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;
import java.util.Map;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static io.restassured.RestAssured.given;


public abstract class BaseSelenideTest {

    protected final ProjectConfig config = ConfigProvider.CONFIG;

    private record ProductRequest(String name, Double price) {
    }

    @BeforeAll
    static void ensureStarterProductExists() {
        ProjectConfig config = ConfigProvider.CONFIG;
        String name = config.getStarterProductName();
        double price = Double.parseDouble(config.getStarterProductPrice());

        List<Map<String, Object>> goods = given()
                .baseUri(config.getApiUrl())
                .queryParam("size", 100)
                .when()
                .get("/goods/list")
                .then()
                .statusCode(200)
                .extract()
                .path("goods");

        boolean exists = goods != null && goods.stream()
                .anyMatch(item -> name.equals(String.valueOf(item.get("name"))));

        if (!exists) {
            given()
                    .baseUri(config.getApiUrl())
                    .auth().basic(config.getAdminUsername(), config.getAdminPassword())
                    .contentType(ContentType.JSON)
                    .body(new ProductRequest(name, price))
                    .when()
                    .post("/goods/add")
                    .then()
                    .statusCode(200);
        }
    }

    @BeforeEach
    void setUpSelenide() {
        Configuration.browser = "chrome";
        Configuration.baseUrl = config.getStandUrl();
        Configuration.timeout = config.getElementTimeoutMs();
    }

    @AfterEach
    void tearDownSelenide() {
        closeWebDriver();
    }
}
