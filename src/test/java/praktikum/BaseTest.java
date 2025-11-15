package praktikum;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.filter.Filter;
import org.junit.BeforeClass;

public abstract class BaseTest {

    protected static final Filter allureFilter = new AllureRestAssured();

    @BeforeClass
    public static void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
    }

    protected String generateRandomEmail() {
        long ts = System.currentTimeMillis();
        return "user" + ts + "@example.com";
    }
}
