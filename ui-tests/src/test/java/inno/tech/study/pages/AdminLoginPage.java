package inno.tech.study.pages;

import com.codeborne.selenide.SelenideElement;
import inno.tech.study.config.ConfigProvider;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class AdminLoginPage {

    private final String adminPath = ConfigProvider.CONFIG.getAdminPath();

    private final SelenideElement usernameInput = $("#username");
    private final SelenideElement passwordInput = $("#password");
    private final SelenideElement loginButton = $("button.primary");
    private final SelenideElement alert = $("div.alert");

    @Step("Открыть страницу авторизации админки")
    public AdminLoginPage openPage() {
        open(adminPath);
        return this;
    }

    public SelenideElement getUsernameInput() {
        return usernameInput;
    }

    public SelenideElement getPasswordInput() {
        return passwordInput;
    }

    public SelenideElement getLoginButton() {
        return loginButton;
    }

    public SelenideElement getAlert() {
        return alert;
    }

    @Step("Ввести логин '{username}'")
    public AdminLoginPage setUsername(String username) {
        usernameInput.clear();
        usernameInput.sendKeys(username);
        return this;
    }

    @Step("Ввести пароль")
    public AdminLoginPage setPassword(String password) {
        passwordInput.clear();
        passwordInput.sendKeys(password);
        return this;
    }

    @Step("Клик «Войти»")
    public AdminLoginPage clickLogin() {
        loginButton.click();
        return this;
    }

    @Step("Войти в админку как '{username}'")
    public AdminProductsPage login(String username, String password) {
        setUsername(username);
        setPassword(password);
        clickLogin();
        return new AdminProductsPage();
    }

    public AdminLoginPageAssert check() {
        return new AdminLoginPageAssert(this);
    }
}
