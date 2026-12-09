package inno.tech.study.pages;

import io.qameta.allure.Step;
import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;

public class AdminLoginPageAssert extends AbstractAssert<AdminLoginPageAssert, AdminLoginPage> {

    public AdminLoginPageAssert(AdminLoginPage actual) {
        super(actual, AdminLoginPageAssert.class);
    }

    @Step("UI: поле логина видно")
    public AdminLoginPageAssert usernameInputIsVisible() {
        actual.getUsernameInput().shouldBe(visible);
        return this;
    }

    @Step("UI: поле пароля видно")
    public AdminLoginPageAssert passwordInputIsVisible() {
        actual.getPasswordInput().shouldBe(visible);
        return this;
    }

    @Step("UI: кнопка «Войти» видна")
    public AdminLoginPageAssert loginButtonIsVisible() {
        actual.getLoginButton().shouldBe(visible);
        return this;
    }

    @Step("UI: поле логина содержит '{text}'")
    public AdminLoginPageAssert usernameHasText(String text) {
        actual.getUsernameInput().shouldHave(value(text));
        return this;
    }

    @Step("UI: поле пароля содержит '{text}'")
    public AdminLoginPageAssert passwordHasText(String text) {
        actual.getPasswordInput().shouldHave(value(text));
        return this;
    }

    @Step("UI: alert виден")
    public AdminLoginPageAssert alertIsVisible() {
        actual.getAlert().shouldBe(visible);
        return this;
    }

    @Step("UI: alert содержит текст '{text}'")
    public AdminLoginPageAssert alertHasText(String text) {
        actual.getAlert().shouldBe(visible).shouldHave(text(text));
        return this;
    }

    public AdminLoginPage page() {
        return actual;
    }
}
