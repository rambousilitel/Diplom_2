package praktikum;

import io.qameta.allure.Description;

import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Test;


import static org.hamcrest.Matchers.*;


public class CreateUserTest extends BaseTest {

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
    @DisplayName("Создание уникального пользователя")
    @Description("Проверка успешной регистрации нового пользователя")
    public void userCanBeCreated() {
        String email = generateRandomEmail();
        User user = new User(email, "password123", "Vasya");

        ValidatableResponse response = userClient.createUser(user);

        accessToken = response.extract().path("accessToken");

        response
                .statusCode(200) //
                .body("success", equalTo(true))
                .body("user.email", equalTo(email))
                .body("user.name", equalTo("Vasya"))
                .body("accessToken", notNullValue());
    }

    @Test
    @DisplayName("Нельзя создать уже зарегистрированного пользователя")
    @Description("Повторная регистрация того же пользователя должна вернуть ошибку")
    public void cannotCreateUserTwice() {
        String email = generateRandomEmail();
        User user = new User(email, "password123", "Vasya");

        ValidatableResponse first = userClient.createUser(user);
        accessToken = first.extract().path("accessToken");

        ValidatableResponse second = userClient.createUser(user);

        second
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Нельзя создать пользователя без обязательного поля")
    @Description("Регистрация без пароля/почты/имени должна вернуть ошибку")
    public void cannotCreateUserWithoutRequiredField() {
        String email = generateRandomEmail();
        User user = new User(email, "", "Vasya"); // без пароля

        ValidatableResponse response = userClient.createUser(user);

        response
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message",
                        equalTo("Email, password and name are required fields"));

    }
}
