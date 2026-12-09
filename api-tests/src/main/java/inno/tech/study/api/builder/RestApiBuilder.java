package inno.tech.study.api.builder;

import inno.tech.study.config.ConfigProvider;
import inno.tech.study.config.ProjectConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * Билдер RequestSpecification (без методов эндпоинтов).
 */
public class RestApiBuilder {

    private final ProjectConfig config = ConfigProvider.CONFIG;

    private String baseUri = config.getApiUrl();
    private boolean json = true;
    private boolean allure = true;
    private boolean logAll = true;
    private boolean withAuth;
    private String username;
    private String password;

    public RestApiBuilder baseUri(String baseUri) {
        this.baseUri = baseUri;
        return this;
    }

    public RestApiBuilder jsonContentType(boolean enabled) {
        this.json = enabled;
        return this;
    }

    public RestApiBuilder withAllure(boolean enabled) {
        this.allure = enabled;
        return this;
    }

    public RestApiBuilder logAll(boolean enabled) {
        this.logAll = enabled;
        return this;
    }

    public RestApiBuilder withAdminAuth() {
        return withAuth(config.getAdminUsername(), config.getAdminPassword());
    }

    public RestApiBuilder withAuth(String username, String password) {
        this.withAuth = true;
        this.username = username;
        this.password = password;
        return this;
    }

    public RestApiBuilder withoutAuth() {
        this.withAuth = false;
        this.username = null;
        this.password = null;
        return this;
    }

    public RequestSpecification build() {
        RequestSpecBuilder builder = new RequestSpecBuilder().setBaseUri(baseUri);
        if (json) {
            builder.setContentType(ContentType.JSON);
        }
        if (allure) {
            builder.addFilter(new AllureRestAssured());
        }
        if (logAll) {
            builder.log(LogDetail.ALL);
        }

        RequestSpecification spec = given().spec(builder.build());
        if (withAuth) {
            spec = spec.auth().preemptive().basic(username, password);
        }
        return spec;
    }
}
