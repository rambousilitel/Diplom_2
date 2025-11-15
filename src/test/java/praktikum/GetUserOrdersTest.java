package praktikum;


import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.path.json.JsonPath;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.Matchers.*;


public class GetUserOrdersTest extends BaseTest {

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

    @Step("Создать пользователя и хотя бы один заказ")
    private void createUserAndOrder() {
        String email = generateRandomEmail();
        User user = new User(email, "password123", "Vasya");

        ValidatableResponse createResponse = userClient.createUser(user);
        accessToken = createResponse.extract().path("accessToken");

        // создаём один заказ
        ValidatableResponse ingredientsResponse = orderClient.getIngredients();
        JsonPath json = ingredientsResponse.extract().body().jsonPath();
        List<String> ids = json.getList("data._id", String.class);
        OrderRequest order = new OrderRequest(ids.subList(0, Math.min(2, ids.size())));
        orderClient.createOrder(accessToken, order);
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    @Description("Авторизованный пользователь может получить список своих заказов")
    public void getOrdersWithAuth() {
        createUserAndOrder();

        ValidatableResponse response = orderClient.getUserOrders(accessToken);

        response
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue());
    }

    @Test
    @DisplayName("Получение заказов неавторизованного пользователя")
    @Description("Без авторизации запрос заказов должен вернуть ошибку 401")
    public void getOrdersWithoutAuth() {
        ValidatableResponse response = orderClient.getUserOrdersWithoutAuth();

        response
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}
