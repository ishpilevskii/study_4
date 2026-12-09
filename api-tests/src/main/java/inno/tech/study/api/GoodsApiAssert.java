package inno.tech.study.api;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assertions;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;

/**
 * ApiAssert: проверки ответов без вызовов эндпоинтов.
 */
public class GoodsApiAssert extends AbstractAssert<GoodsApiAssert, Response> {

    public GoodsApiAssert(Response actual) {
        super(actual, GoodsApiAssert.class);
    }

    @Step("API: статус код = {expected}")
    public GoodsApiAssert statusCodeIs(int expected) {
        Assertions.assertThat(actual.statusCode()).as("Код ответа").isEqualTo(expected);
        return this;
    }

    @Step("API: message = '{expected}'")
    public GoodsApiAssert messageIs(String expected) {
        Assertions.assertThat(actual.jsonPath().getString("message")).as("Поле message").isEqualTo(expected);
        return this;
    }

    @Step("API: data.id присутствует и положительный")
    public GoodsApiAssert dataIdIsPositive() {
        Assertions.assertThat(actual.jsonPath().getInt("data.id")).as("data.id").isNotNull().isPositive();
        return this;
    }

    @Step("API: ошибка name = '{expected}'")
    public GoodsApiAssert nameErrorIs(String expected) {
        Assertions.assertThat(actual.jsonPath().getString("name")).as("name").isEqualTo(expected);
        return this;
    }

    @Step("API: ошибка price = '{expected}'")
    public GoodsApiAssert priceErrorIs(String expected) {
        Assertions.assertThat(actual.jsonPath().getString("price")).as("price").isEqualTo(expected);
        return this;
    }

    @Step("API: список goods пуст")
    public GoodsApiAssert goodsListIsEmpty() {
        Assertions.assertThat(actual.jsonPath().getList("goods")).as("Список товаров").isEmpty();
        return this;
    }

    @Step("API: GET list пустой — 200, goods=[]")
    public GoodsApiAssert listIsEmpty() {
        actual.then().log().all().statusCode(200).body("goods", empty());
        return this;
    }

    @Step("API: list содержит товар id={id}, name={name}, price={price}")
    public GoodsApiAssert listContainsGood(int id, String name, float price) {
        actual.then()
                .log().all()
                .statusCode(200)
                .body("goods.find { it.id == " + id + " }.id", equalTo(id))
                .body("goods.find { it.id == " + id + " }.name", equalTo(name))
                .body("goods.find { it.id == " + id + " }.price", equalTo(price));
        return this;
    }

    @Step("API: тело товара id={id}, name={name}, price={price}")
    public GoodsApiAssert goodBodyIs(int id, String name, float price) {
        actual.then()
                .log().all()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("name", equalTo(name))
                .body("price", equalTo(price));
        return this;
    }

    @Step("API: товар не найден — 404, id={fakeId}")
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

    @Step("API: PATCH — пустое имя (400)")
    public GoodsApiAssert patchNameEmptyError() {
        actual.then().log().all().statusCode(400).body("name", equalTo("Name cannot be empty"));
        return this;
    }

    @Step("API: then status = {expected}")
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
