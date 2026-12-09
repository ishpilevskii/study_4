package inno.tech.study.pages;

import org.assertj.core.api.AbstractAssert;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;

public class AdminLoginPageAssert extends AbstractAssert<AdminLoginPageAssert, AdminLoginPage> {

    public AdminLoginPageAssert(AdminLoginPage actual) {
        super(actual, AdminLoginPageAssert.class);
    }

    public AdminLoginPageAssert usernameInputIsVisible() {
        actual.getUsernameInput().shouldBe(visible);
        return this;
    }

    public AdminLoginPageAssert passwordInputIsVisible() {
        actual.getPasswordInput().shouldBe(visible);
        return this;
    }

    public AdminLoginPageAssert loginButtonIsVisible() {
        actual.getLoginButton().shouldBe(visible);
        return this;
    }

    public AdminLoginPageAssert usernameHasText(String text) {
        actual.getUsernameInput().shouldHave(value(text));
        return this;
    }

    public AdminLoginPageAssert passwordHasText(String text) {
        actual.getPasswordInput().shouldHave(value(text));
        return this;
    }

    public AdminLoginPageAssert alertIsVisible() {
        actual.getAlert().shouldBe(visible);
        return this;
    }

    public AdminLoginPageAssert alertHasText(String text) {
        actual.getAlert().shouldBe(visible).shouldHave(text(text));
        return this;
    }

    public AdminLoginPage page() {
        return actual;
    }
}
