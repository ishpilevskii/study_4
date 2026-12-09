package inno.tech.study;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import inno.tech.study.api.GoodsApi;
import inno.tech.study.config.ConfigProvider;
import inno.tech.study.config.ProjectConfig;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import static com.codeborne.selenide.Selenide.closeWebDriver;

public abstract class BaseSelenideTest {

    protected final ProjectConfig config = ConfigProvider.CONFIG;
    protected final GoodsApi goodsApi = new GoodsApi();

    @BeforeAll
    static void setUpAllureAndStarterProduct() {
        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide()
                        .screenshots(true)
                        .savePageSource(true));

        ProjectConfig config = ConfigProvider.CONFIG;
        new GoodsApi().ensureStarterProductExists(
                config.getStarterProductName(),
                Double.parseDouble(config.getStarterProductPrice()));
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
