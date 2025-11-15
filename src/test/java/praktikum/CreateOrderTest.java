package praktikum;

import io.qameta.allure.Description;

import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.Step;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Test;


import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;


public class CreateOrderTest extends BaseTest {

    private final UserClient userClient = new UserClient();
    private final OrderClient orderClient = new OrderClient();
    private String accessToken;

    @After
    @Step("Удалить тестового пользователя после теста")
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Step("Получить валидные id ингредиентов")
    private List<String> getValidIngredientIds() {
        ValidatableResponse ingredientsResponse = orderClient.getIngredients();
        JsonPath json = ingredientsResponse.extract().body().jsonPath();
        List<String> ids = json.getList("data._id", String.class);
        return ids.subList(0, Math.min(2, ids.size()));
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    @Description("Авторизованный пользователь может создать заказ с ингредиентами")
    public void createOrderWithAuthAndIngredients() {
        String email = generateRandomEmail();
        User user = new User(email, "password123", "Vasya");
        ValidatableResponse createResponse = userClient.createUser(user);
        accessToken = createResponse.extract().path("accessToken");

        List<String> ingredients = getValidIngredientIds();
        OrderRequest order = new OrderRequest(ingredients);

        ValidatableResponse response = orderClient.createOrder(accessToken, order);

        response
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации с ингредиентами")
    @Description("Неавторизованный пользователь тоже может создать заказ")
    public void createOrderWithoutAuthWithIngredients() {
        List<String> ingredients = getValidIngredientIds();
        OrderRequest order = new OrderRequest(ingredients);

        ValidatableResponse response = orderClient.createOrderWithoutAuth(order);

        response
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Запрос без ингредиентов должен вернуть ошибку")
    public void createOrderWithoutIngredients() {
        OrderRequest order = new OrderRequest(Collections.emptyList());

        ValidatableResponse response = orderClient.createOrderWithoutAuth(order);

        response
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    @Description("Заказ с несуществующими id ингредиентов должен вернуть ошибку")
    public void createOrderWithWrongIngredientHash() {
        OrderRequest order = new OrderRequest(
                Arrays.asList("invalidId1", "invalidId2"));

        ValidatableResponse response = orderClient.createOrderWithoutAuth(order);

        response
                .statusCode(500)
                .body(notNullValue());
    }
}
