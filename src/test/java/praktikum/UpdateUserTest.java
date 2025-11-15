package praktikum;

import io.qameta.allure.Description;

import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Test;


import static org.hamcrest.Matchers.*;


public class UpdateUserTest extends BaseTest {

    private final UserClient userClient = new UserClient();
    private String accessToken;

    @After
    @Step("Удалить тестового пользователя после теста")
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Изменение данных пользователя с авторизацией")
    @Description("Авторизованный пользователь может изменить любое поле")
    public void updateUserWithAuth() {
        String email = generateRandomEmail();
        String password = "password123";
        User user = new User(email, password, "Vasya");

        ValidatableResponse createResponse = userClient.createUser(user);
        accessToken = createResponse.extract().path("accessToken");

        // меняем email
        String newEmail = generateRandomEmail();
        User newData = new User(newEmail, password, "VasyaNew");

        ValidatableResponse updateResponse = userClient.updateUser(accessToken, newData);

        updateResponse
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(newEmail))
                .body("user.name", equalTo("VasyaNew"));
    }

    @Test
    @DisplayName("Изменение данных пользователя без авторизации")
    @Description("Неавторизованный пользователь не может изменить данные")
    public void updateUserWithoutAuth() {
        String email = generateRandomEmail();
        String password = "password123";
        User user = new User(email, password, "Vasya");

        // создаём пользователя, но токен не будем использовать
        ValidatableResponse createResponse = userClient.createUser(user);
        accessToken = createResponse.extract().path("accessToken");

        User newData = new User(generateRandomEmail(), password, "VasyaNew");

        ValidatableResponse response = new UserClient()
                .updateUser(null, newData); // отправим без токена

        response
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}
