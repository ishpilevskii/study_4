package inno.tech.study.api;

import inno.tech.study.api.builder.RestApiBuilder;
import inno.tech.study.api.dto.ProductRequest;
import inno.tech.study.config.ConfigProvider;
import inno.tech.study.config.Endpoints;
import inno.tech.study.config.ProjectConfig;
import io.qameta.allure.Step;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

/**
 * basicApi: обращения к эндпоинтам через RestApiBuilder.
 */
public class GoodsApi {

    private final ProjectConfig config = ConfigProvider.CONFIG;

    @Step("POST goods/add — name={name}, price={price}")
    public Response addGood(String name, Double price) {
        return new RestApiBuilder()
                .withAdminAuth()
                .build()
                .body(new ProductRequest(name, price))
                .when()
                .post(config.getEndpointGoodsAdd());
    }

    @Step("DELETE goods/{id}")
    public Response deleteGood(int id) {
        return new RestApiBuilder()
                .jsonContentType(false)
                .withAdminAuth()
                .build()
                .when()
                .delete(Endpoints.goodsById(config, id));
    }

    @Step("GET goods/list — page={page}, size={size}")
    public Response listGoods(int page, int size) {
        return new RestApiBuilder()
                .withoutAuth()
                .build()
                .queryParam("page", page)
                .queryParam("size", size)
                .when()
                .get(config.getEndpointGoodsList());
    }

    @Step("GET goods/list")
    public Response listGoods() {
        return listGoods(0, 100);
    }

    @Step("GET goods/{id}")
    public Response getGoodById(int id) {
        return new RestApiBuilder()
                .withAdminAuth()
                .build()
                .when()
                .get(Endpoints.goodsById(config, id));
    }

    @Step("PATCH goods/{id} — name={name}, price={price}")
    public Response patchGood(int id, String name, Double price) {
        return new RestApiBuilder()
                .withAdminAuth()
                .build()
                .body(new ProductRequest(name, price))
                .when()
                .patch(Endpoints.goodsById(config, id));
    }

    @Step("Очистить все товары")
    public void clearAllGoods() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String body = listGoods(0, 100)
                    .then()
                    .statusCode(200)
                    .extract()
                    .asString();
            List<Map<String, Object>> goods = JsonPath.from(body).getList("goods");
            if (goods == null || goods.isEmpty()) {
                return;
            }
            for (Map<String, Object> good : goods) {
                Number id = (Number) good.get("id");
                deleteGood(id.intValue()).then().statusCode(200);
            }
        }
        throw new AssertionError("Не удалось очистить список товаров за 10 попыток");
    }

    @Step("Создать товар и вернуть id: name={name}, price={price}")
    public int createGoodAndGetId(String name, double price) {
        Response response = addGood(name, price);
        new GoodsApiAssert(response).statusCodeIs(200);
        return response.jsonPath().getInt("data.id");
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
