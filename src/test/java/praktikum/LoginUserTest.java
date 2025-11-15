package praktikum;

import io.qameta.allure.Description;

import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Test;


import static org.hamcrest.Matchers.*;


public class LoginUserTest extends BaseTest {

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
    @DisplayName("Логин под существующим пользователем")
    @Description("Пользователь может авторизоваться после регистрации")
    public void loginWithValidCredentials() {
        String email = generateRandomEmail();
        String password = "password123";
        User user = new User(email, password, "Vasya");

        // создаём пользователя
        ValidatableResponse createResponse = userClient.createUser(user);
        accessToken = createResponse.extract().path("accessToken");

        // логинимся
        Credentials credentials = new Credentials(email, password);
        ValidatableResponse loginResponse = userClient.login(credentials);

        loginResponse
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(email))
                .body("accessToken", notNullValue());
    }

    @Test
    @DisplayName("Логин с неверным логином и паролем")
    @Description("Авторизация с некорректными данными должна возвращать ошибку")
    public void loginWithWrongCredentials() {
        Credentials credentials =
                new Credentials("wrong" + generateRandomEmail(), "wrongPassword");

        ValidatableResponse loginResponse = userClient.login(credentials);

        loginResponse
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}
