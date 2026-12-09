package inno.tech.study;

import inno.tech.study.api.GoodsApi;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

@Tag("api")
@Epic("SmartShop API")
@Feature("Goods")
@DisplayName("Тема 4: API тесты товаров")
public class TestTheme4Task2 {

    private static final GoodsApi api = new GoodsApi();

    @BeforeAll
    static void clearBeforeAll() {
        api.clearAllGoods();
    }

    @AfterAll
    static void clearAfterAll() {
        api.clearAllGoods();
    }

    @Nested
    @DisplayName("GET /goods/list")
    class GoodsListTests {

        @BeforeEach
        void ensureEmptyList() {
            api.clearAllGoods();
        }

        @Test
        @DisplayName("Пустой список — 200 и goods=[]")
        void listReturns200WhenEmpty() {
            api.check(api.listGoods()).listIsEmpty();
        }

        @Test
        @DisplayName("Список с товаром — 200 и корректные поля")
        void listReturns200WithGoods() {
            Response resp = api.addGood("list-item", 10.0);
            int id = resp.jsonPath().getInt("data.id");

            try {
                api.check(api.listGoods(0, 10))
                        .listContainsGood(id, "list-item", 10.0f);
            } finally {
                api.deleteGood(id);
            }
        }
    }

    @Nested
    @DisplayName("POST /goods/add")
    class AddGoodsTests {

        @Test
        @DisplayName("Успешное добавление — 200")
        void addReturns200() {
            Response newGood = api.addGood("coffee", 2.5);
            try {
                api.check(newGood)
                        .statusCodeIs(200)
                        .messageIs("success")
                        .dataIdIsPositive();
            } finally {
                int testGoodId = newGood.jsonPath().getInt("data.id");
                api.deleteGood(testGoodId);
            }
        }

        @Test
        @DisplayName("Пустое имя — 400")
        void addReturns400WhenNameEmpty() {
            Response newGood = api.addGood("", 2.5);
            api.check(newGood)
                    .statusCodeIs(400)
                    .nameErrorIs("Name cannot be empty");
        }

        @Test
        @DisplayName("Отрицательная цена — 400")
        void addReturns400WhenPriceNegative() {
            Response newGood = api.addGood("negative", -1.0);
            api.check(newGood)
                    .statusCodeIs(400)
                    .priceErrorIs("Price can not be less, than 0");
        }

        @Test
        @DisplayName("Дубликат имени — 400")
        void addReturns400WhenNameDuplicated() {
            Response firstGood = api.addGood("unique-name", 1.0);
            Response secondGood = api.addGood("unique-name", 1.0);

            api.check(secondGood)
                    .statusCodeIs(400)
                    .messageIs("Good with name 'unique-name' already exists!");
            int id = firstGood.jsonPath().getInt("data.id");
            api.deleteGood(id);
        }
    }

    @Nested
    @DisplayName("GET /goods/{id}")
    class GetGoodsByIdTests {

        private int id;
        private final String name = "by-id";
        private final Double price = 7.5;

        @BeforeEach
        void setUp() {
            Response idGood = api.addGood(name, price);
            id = idGood.jsonPath().getInt("data.id");
        }

        @AfterEach
        void tearDown() {
            api.deleteGood(id);
        }

        @Test
        @DisplayName("Существующий id — 200")
        void getByIdReturns200() {
            api.check(api.getGoodById(id))
                    .goodBodyIs(id, name, price.floatValue());
        }

        @Test
        @DisplayName("Несуществующий id — 404")
        void getByIncorrectId() {
            int fakeId = id + 1;
            api.check(api.getGoodById(fakeId)).goodNotFound(fakeId);
        }
    }

    @Nested
    @DisplayName("PATCH /goods/{id}")
    class PatchGoodsTests {

        @Test
        @DisplayName("Успешное обновление — 200")
        void patchReturns200() {
            Response resp = api.addGood("coffee", 3.0);
            int id = resp.jsonPath().getInt("data.id");
            try {
                api.check(api.patchGood(id, "patched", 9.9))
                        .patchedGoodIs(id, "patched", 9.9f);
            } finally {
                api.deleteGood(id);
            }
        }

        @Test
        @DisplayName("Пустое имя при PATCH — 400")
        void patchReturns400WhenNameEmpty() {
            Response resp = api.addGood("coffee", 3.0);
            int id = resp.jsonPath().getInt("data.id");
            try {
                api.check(api.patchGood(id, "", 1.0)).patchNameEmptyError();
            } finally {
                api.deleteGood(id);
            }
        }

        @Test
        @DisplayName("Дубликат имени при PATCH — 400")
        void patchReturns400WhenNameDuplicated() {
            Response fakeResp = api.addGood("taken-name", 3.0);
            int fakeId = fakeResp.jsonPath().getInt("data.id");
            Response resp = api.addGood("coffee", 3.0);
            int id = resp.jsonPath().getInt("data.id");
            try {
                api.check(api.patchGood(id, "taken-name", 1.0)).thenStatusCodeIs(400);
            } finally {
                api.deleteGood(id);
                api.deleteGood(fakeId);
            }
        }

        @Test
        @DisplayName("Несуществующий id при PATCH — 404")
        void patchReturns404WhenNotFound() {
            api.check(api.patchGood(999999, "ghost", 1.0)).thenStatusCodeIs(404);
        }
    }

    @Nested
    @DisplayName("DELETE /goods/{id}")
    class DeleteGoodsTests {

        @BeforeEach
        void ensureEmptyBeforeDelete() {
            api.clearAllGoods();
        }

        @Test
        @DisplayName("Успешное удаление — 200, список пуст")
        void deleteReturns200() {
            Response resp = api.addGood("to-delete", 4.0);
            int id = resp.jsonPath().getInt("data.id");

            Response respDeleteGoods = api.deleteGood(id);
            api.check(respDeleteGoods).statusCodeIs(200);

            Response listGoods = api.listGoods();
            api.check(listGoods)
                    .statusCodeIs(200)
                    .goodsListIsEmpty();
        }

        @Test
        @DisplayName("Удаление несуществующего — 404")
        @Description("DELETE /goods/999999")
        void deleteReturns404WhenNotFound() {
            api.check(api.deleteGood(999999)).thenStatusCodeIs(404);
        }
    }
}
