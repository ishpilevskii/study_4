package inno.tech.study.api;

import inno.tech.study.config.ConfigProvider;
import inno.tech.study.config.ProjectConfig;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class GoodsApi {

    private final ProjectConfig config = ConfigProvider.CONFIG;

    private final AllureRestAssured allureFilter = new AllureRestAssured();

    private final RequestSpecification authSpec = new RequestSpecBuilder()
            .setBaseUri(config.getApiUrl())
            .setContentType(ContentType.JSON)
            .addFilter(allureFilter)
            .log(LogDetail.ALL)
            .build();

    private final RequestSpecification noAuthSpec = new RequestSpecBuilder()
            .setBaseUri(config.getApiUrl())
            .setContentType(ContentType.JSON)
            .addFilter(allureFilter)
            .log(LogDetail.ALL)
            .build();

    private RequestSpecification withAdminAuth(RequestSpecification spec) {
        return given()
                .spec(spec)
                .auth().preemptive().basic(config.getAdminUsername(), config.getAdminPassword());
    }

    public RequestSpecification authSpec() {
        return authSpec;
    }

    public RequestSpecification noAuthSpec() {
        return noAuthSpec;
    }

    @Step("POST /goods/add — добавить товар name={name}, price={price}")
    public Response addGood(String name, Double price) {
        return withAdminAuth(authSpec)
                .body(new ProductRequest(name, price))
                .when()
                .post("/goods/add");
    }

    @Step("DELETE /goods/{id} — удалить товар")
    public Response deleteGood(int id) {
        return given()
                .baseUri(config.getApiUrl())
                .filter(allureFilter)
                .auth().preemptive().basic(config.getAdminUsername(), config.getAdminPassword())
                .when()
                .delete("/goods/" + id);
    }

    @Step("GET /goods/list — список товаров (page={page}, size={size})")
    public Response listGoods(int page, int size) {
        return given()
                .spec(noAuthSpec)
                .queryParam("page", page)
                .queryParam("size", size)
                .when()
                .get("/goods/list");
    }

    @Step("GET /goods/list — список товаров")
    public Response listGoods() {
        return listGoods(0, 100);
    }

    @Step("GET /goods/{id} — получить товар по id")
    public Response getGoodById(int id) {
        return withAdminAuth(authSpec)
                .when()
                .get("/goods/" + id);
    }

    @Step("PATCH /goods/{id} — обновить товар name={name}, price={price}")
    public Response patchGood(int id, String name, Double price) {
        return withAdminAuth(authSpec)
                .body(new ProductRequest(name, price))
                .when()
                .patch("/goods/" + id);
    }

    @Step("Очистить все товары через API")
    public void clearAllGoods() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String body = given()
                    .baseUri(config.getApiUrl())
                    .queryParam("page", 0)
                    .queryParam("size", 100)
                    .when()
                    .get("/goods/list")
                    .then()
                    .statusCode(200)
                    .extract()
                    .asString();

            List<Map<String, Object>> goods = io.restassured.path.json.JsonPath.from(body).getList("goods");
            if (goods == null || goods.isEmpty()) {
                return;
            }
            for (Map<String, Object> good : goods) {
                Number id = (Number) good.get("id");
                given()
                        .baseUri(config.getApiUrl())
                        .filter(allureFilter)
                        .auth().preemptive().basic(config.getAdminUsername(), config.getAdminPassword())
                        .when()
                        .delete("/goods/" + id.intValue())
                        .then()
                        .statusCode(200);
            }
        }
        throw new AssertionError("Не удалось очистить список товаров за 10 попыток");
    }

    @Step("Создать товар через API и вернуть id: name={name}, price={price}")
    public int createGoodAndGetId(String name, double price) {
        Response response = addGood(name, price);
        new GoodsApiAssert(response).statusCodeIs(200);
        Integer id = response.jsonPath().getInt("data.id");
        return id;
    }

    @Step("Найти id товара по имени '{name}'")
    public Integer findGoodIdByName(String name) {
        Response response = listGoods(0, 100);
        new GoodsApiAssert(response).statusCodeIs(200);
        return response.jsonPath().get("goods.find { it.name == '" + name + "' }.id");
    }

    @Step("Убедиться, что стартовый товар '{name}' существует")
    public void ensureStarterProductExists(String name, double price) {
        List<Map<String, Object>> goods = listGoods(0, 100)
                .then()
                .statusCode(200)
                .extract()
                .path("goods");

        boolean exists = goods != null && goods.stream()
                .anyMatch(item -> name.equals(String.valueOf(item.get("name"))));

        if (!exists) {
            addGood(name, price).then().statusCode(200);
        }
    }

    public GoodsApiAssert check(Response response) {
        return new GoodsApiAssert(response);
    }
}
