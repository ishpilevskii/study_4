package inno.tech.study.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assertions;

import static org.hamcrest.Matchers.*;

public class GoodsApiAssert extends AbstractAssert<GoodsApiAssert, Response> {

    public GoodsApiAssert(Response actual) {
        super(actual, GoodsApiAssert.class);
    }

    @Step("API: статус код = {expected}")
    public GoodsApiAssert statusCodeIs(int expected) {
        Assertions.assertThat(actual.statusCode())
                .as("Код ответа")
                .isEqualTo(expected);
        return this;
    }

    @Step("API: message = '{expected}'")
    public GoodsApiAssert messageIs(String expected) {
        Assertions.assertThat(actual.jsonPath().getString("message"))
                .as("Поле message")
                .isEqualTo(expected);
        return this;
    }

    @Step("API: data.id присутствует и положительный")
    public GoodsApiAssert dataIdIsPositive() {
        Assertions.assertThat(actual.jsonPath().getInt("data.id"))
                .as("В поле data.id отсутствует значение")
                .isNotNull();
        Assertions.assertThat(actual.jsonPath().getInt("data.id"))
                .as("В поле data.id отрицательное значение")
                .isPositive();
        return this;
    }

    @Step("API: ошибка name = '{expected}'")
    public GoodsApiAssert nameErrorIs(String expected) {
        Assertions.assertThat(actual.jsonPath().getString("name"))
                .as("Сообщение об ошибке name")
                .isEqualTo(expected);
        return this;
    }

    @Step("API: ошибка price = '{expected}'")
    public GoodsApiAssert priceErrorIs(String expected) {
        Assertions.assertThat(actual.jsonPath().getString("price"))
                .as("Сообщение об ошибке price")
                .isEqualTo(expected);
        return this;
    }

    @Step("API: список goods пуст")
    public GoodsApiAssert goodsListIsEmpty() {
        Assertions.assertThat(actual.jsonPath().getList("goods"))
                .as("Список товаров не пустой")
                .isEmpty();
        return this;
    }

    @Step("API: GET /goods/list пустой — status 200, goods=[]")
    public GoodsApiAssert listIsEmpty() {
        actual.then()
                .log().all()
                .statusCode(200)
                .body("goods", empty());
        return this;
    }

    @Step("API: GET /goods/list содержит товар id={id}, name={name}, price={price}")
    public GoodsApiAssert listContainsGood(int id, String name, float price) {
        actual.then()
                .log().all()
                .statusCode(200)
                .body("goods.find { it.id == " + id + " }.id", equalTo(id))
                .body("goods.find { it.id == " + id + " }.name", equalTo(name))
                .body("goods.find { it.id == " + id + " }.price", equalTo(price));
        return this;
    }

    @Step("API: GET /goods/{id} — товар id={id}, name={name}, price={price}")
    public GoodsApiAssert goodBodyIs(int id, String name, float price) {
        actual.then()
                .log().all()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("name", equalTo(name))
                .body("price", equalTo(price));
        return this;
    }

    @Step("API: товар не найден — 404, message содержит id={fakeId}")
    public GoodsApiAssert goodNotFound(int fakeId) {
        actual.then()
                .log().all()
                .statusCode(404)
                .body("id", nullValue())
                .body("message", equalTo("Good with id '" + fakeId + "' is not found!"));
        return this;
    }

    @Step("API: PATCH успешен — id={id}, name={name}, price={price}")
    public GoodsApiAssert patchedGoodIs(int id, String name, float price) {
        actual.then()
                .log().all()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("name", equalTo(name))
                .body("price", equalTo(price));
        return this;
    }

    @Step("API: PATCH — ошибка пустого имени (400)")
    public GoodsApiAssert patchNameEmptyError() {
        actual.then()
                .log().all()
                .statusCode(400)
                .body("name", equalTo("Name cannot be empty"));
        return this;
    }

    @Step("API: статус код ответа через then() = {expected}")
    public GoodsApiAssert thenStatusCodeIs(int expected) {
        actual.then().log().all().statusCode(expected);
        return this;
    }

    @Step("API: id созданного товара не null")
    public GoodsApiAssert createdIdIsNotNull(Integer id) {
        Assertions.assertThat(id).as("API должен вернуть id товара").isNotNull();
        return this;
    }

    public Response response() {
        return actual;
    }
}
