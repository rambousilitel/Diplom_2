package praktikum;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;

import static io.restassured.RestAssured.given;

public class OrderClient {

    private static final String ORDERS_PATH = "/api/orders";
    private static final String INGREDIENTS_PATH = "/api/ingredients";

    @Step("Получить список ингредиентов")
    public ValidatableResponse getIngredients() {
        return given()
                .filter(BaseTest.allureFilter)
                .get(INGREDIENTS_PATH)
                .then();
    }

    @Step("Создать заказ c авторизацией")
    public ValidatableResponse createOrder(String token, OrderRequest order) {
        return given()
                .filter(BaseTest.allureFilter)
                .header("Authorization", token)
                .header("Content-Type", "application/json")
                .body(order)
                .when()
                .post(ORDERS_PATH)
                .then();
    }

    @Step("Создать заказ без авторизации")
    public ValidatableResponse createOrderWithoutAuth(OrderRequest order) {
        return given()
                .filter(BaseTest.allureFilter)
                .header("Content-Type", "application/json")
                .body(order)
                .when()
                .post(ORDERS_PATH)
                .then();
    }

    @Step("Получить заказы пользователя (с авторизацией)")
    public ValidatableResponse getUserOrders(String token) {
        return given()
                .filter(BaseTest.allureFilter)
                .header("Authorization", token)
                .when()
                .get(ORDERS_PATH)
                .then();
    }

    @Step("Получить заказы пользователя без авторизации")
    public ValidatableResponse getUserOrdersWithoutAuth() {
        return given()
                .filter(BaseTest.allureFilter)
                .when()
                .get(ORDERS_PATH)
                .then();
    }
}
