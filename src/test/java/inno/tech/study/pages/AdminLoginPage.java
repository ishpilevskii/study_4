package inno.tech.study.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

public class AdminLoginPage {

    private final SelenideElement usernameInput = $("#username");
    private final SelenideElement passwordInput = $("#password");
    private final SelenideElement loginButton = $("button.primary");
    private final SelenideElement alert = $("div.alert");

    public AdminLoginPage openPage() {
        open("/admin");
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

    public AdminLoginPage setUsername(String username) {
        usernameInput.clear();
        usernameInput.sendKeys(username);
        return this;
    }

    public AdminLoginPage setPassword(String password) {
        passwordInput.clear();
        passwordInput.sendKeys(password);
        return this;
    }

    public AdminLoginPage clickLogin() {
        loginButton.click();
        return this;
    }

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
