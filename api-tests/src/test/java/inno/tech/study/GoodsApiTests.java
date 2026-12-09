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
@DisplayName("API: все эндпоинты /goods")
public class GoodsApiTests {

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
    @DisplayName("GET goods/list")
    class GoodsListTests {

        @BeforeEach
        void ensureEmptyList() {
            api.clearAllGoods();
        }

        @Test
        @Tag("smoke")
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
                api.check(api.listGoods(0, 10)).listContainsGood(id, "list-item", 10.0f);
            } finally {
                api.deleteGood(id);
            }
        }
    }

    @Nested
    @DisplayName("POST goods/add")
    class AddGoodsTests {

        @Test
        @Tag("smoke")
        @DisplayName("Успешное добавление — 200")
        void addReturns200() {
            Response newGood = api.addGood("coffee", 2.5);
            try {
                api.check(newGood).statusCodeIs(200).messageIs("success").dataIdIsPositive();
            } finally {
                api.deleteGood(newGood.jsonPath().getInt("data.id"));
            }
        }

        @Test
        @DisplayName("Пустое имя — 400")
        void addReturns400WhenNameEmpty() {
            api.check(api.addGood("", 2.5)).statusCodeIs(400).nameErrorIs("Name cannot be empty");
        }

        @Test
        @DisplayName("Отрицательная цена — 400")
        void addReturns400WhenPriceNegative() {
            api.check(api.addGood("negative", -1.0))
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
            api.deleteGood(firstGood.jsonPath().getInt("data.id"));
        }
    }

    @Nested
    @DisplayName("GET goods/{id}")
    class GetGoodsByIdTests {

        private int id;
        private final String name = "by-id";
        private final Double price = 7.5;

        @BeforeEach
        void setUp() {
            id = api.addGood(name, price).jsonPath().getInt("data.id");
        }

        @AfterEach
        void tearDown() {
            api.deleteGood(id);
        }

        @Test
        @Tag("smoke")
        @DisplayName("Существующий id — 200")
        void getByIdReturns200() {
            api.check(api.getGoodById(id)).goodBodyIs(id, name, price.floatValue());
        }

        @Test
        @DisplayName("Несуществующий id — 404")
        void getByIncorrectId() {
            int fakeId = id + 1;
            api.check(api.getGoodById(fakeId)).goodNotFound(fakeId);
        }
    }

    @Nested
    @DisplayName("PATCH goods/{id}")
    class PatchGoodsTests {

        @Test
        @Tag("smoke")
        @DisplayName("Успешное обновление — 200")
        void patchReturns200() {
            int id = api.addGood("coffee", 3.0).jsonPath().getInt("data.id");
            try {
                api.check(api.patchGood(id, "patched", 9.9)).patchedGoodIs(id, "patched", 9.9f);
            } finally {
                api.deleteGood(id);
            }
        }

        @Test
        @DisplayName("Пустое имя при PATCH — 400")
        void patchReturns400WhenNameEmpty() {
            int id = api.addGood("coffee", 3.0).jsonPath().getInt("data.id");
            try {
                api.check(api.patchGood(id, "", 1.0)).patchNameEmptyError();
            } finally {
                api.deleteGood(id);
            }
        }

        @Test
        @DisplayName("Дубликат имени при PATCH — 400")
        void patchReturns400WhenNameDuplicated() {
            int fakeId = api.addGood("taken-name", 3.0).jsonPath().getInt("data.id");
            int id = api.addGood("coffee", 3.0).jsonPath().getInt("data.id");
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
    @DisplayName("DELETE goods/{id}")
    class DeleteGoodsTests {

        @BeforeEach
        void ensureEmptyBeforeDelete() {
            api.clearAllGoods();
        }

        @Test
        @Tag("smoke")
        @DisplayName("Успешное удаление — 200, список пуст")
        void deleteReturns200() {
            int id = api.addGood("to-delete", 4.0).jsonPath().getInt("data.id");
            api.check(api.deleteGood(id)).statusCodeIs(200);
            api.check(api.listGoods()).statusCodeIs(200).goodsListIsEmpty();
        }

        @Test
        @DisplayName("Удаление несуществующего — 404")
        @Description("DELETE несуществующего id")
        void deleteReturns404WhenNotFound() {
            api.check(api.deleteGood(999999)).thenStatusCodeIs(404);
        }
    }
}
