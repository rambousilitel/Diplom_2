package praktikum;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class UserClient {

    private static final String REGISTER_PATH = "/api/auth/register";
    private static final String LOGIN_PATH = "/api/auth/login";
    private static final String USER_PATH = "/api/auth/user";

    @Step("Создать пользователя {user.email}")
    public ValidatableResponse createUser(User user) {
        return given()
                .filter(BaseTest.allureFilter)
                .header("Content-Type", "application/json")
                .body(user)
                .when()
                .post(REGISTER_PATH)
                .then();
    }

    @Step("Логин пользователя {credentials.email}")
    public ValidatableResponse login(Credentials credentials) {
        return given()
                .filter(BaseTest.allureFilter)
                .header("Content-Type", "application/json")
                .body(credentials)
                .when()
                .post(LOGIN_PATH)
                .then();
    }



    @Step("Изменить данные пользователя")
    public ValidatableResponse updateUser(String token, User newData) {
        RequestSpecification spec = given()
                .filter(BaseTest.allureFilter)
                .header("Content-Type", "application/json")
                .body(newData);

        if (token != null) {
            spec.header("Authorization", token);
        }

        return spec
                .when()
                .patch(USER_PATH)
                .then();
    }


    @Step("Удалить пользователя")
    public ValidatableResponse deleteUser(String token) {
        return given()
                .filter(BaseTest.allureFilter)
                .header("Authorization", token)
                .when()
                .delete(USER_PATH)
                .then();
    }
}
