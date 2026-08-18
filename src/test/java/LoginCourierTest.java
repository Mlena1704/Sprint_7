import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.Courier;
import models.CourierCredentials;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class LoginCourierTest {
    private final String baseUrl = "https://qa-scooter.praktikum-services.ru/";
    private String login;
    private String password;
    private int courierId;

    @Before
    public void setUp() {
        login = RandomStringUtils.randomAlphanumeric(8);
        password = RandomStringUtils.randomAlphanumeric(8);
        courierId = 0;

        // Предварительно создаем курьера для тестов авторизации
        Courier courier = new Courier(login, password, "Логин");
        sendCreateCourierRequest(courier);
    }

    @After
    public void tearDown() {
        if (courierId != 0) {
            deleteCourier(courierId);
        }
    }

    @Step("Создание предварительного курьера в системе")
    public void sendCreateCourierRequest(Courier courier) {
        given()
                .filter(new AllureRestAssured())
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .body(courier)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Авторизация курьера под логином {credentials.login}")
    public Response sendLoginCourierRequest(CourierCredentials credentials) {
        return given()
                .filter(new AllureRestAssured())
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .body(credentials)
                .when()
                .post("/api/v1/courier/login");
    }

    @Step("Удаление курьера с ID: {id}")
    public void deleteCourier(int id) {
        given()
                .filter(new AllureRestAssured())
                .baseUri(baseUrl)
                .when()
                .delete("/api/v1/courier/" + id);
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    public void courierCanLogin() {
        CourierCredentials credentials = new CourierCredentials(login, password);
        Response response = sendLoginCourierRequest(credentials);

        response.then().assertThat().statusCode(200).body("id", notNullValue());
        courierId = response.path("id"); // Сохраняем ID для удаления в tearDown
    }

    @Test
    @DisplayName("Ошибка авторизации с неверным паролем")
    public void loginWithWrongPasswordReturnsError() {
        CourierCredentials credentials = new CourierCredentials(login, "WrongPass_123");
        Response response = sendLoginCourierRequest(credentials);

        response.then().assertThat().statusCode(404).body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка авторизации без логина")
    public void loginWithoutLoginReturnsError() {
        CourierCredentials credentials = new CourierCredentials("", password);
        Response response = sendLoginCourierRequest(credentials);

        response.then().assertThat().statusCode(400).body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Ошибка авторизации несуществующего пользователя")
    public void loginWithNonExistentCourierReturnsError() {
        CourierCredentials credentials = new CourierCredentials("NonExistentUserXYZ_123", "pass");
        Response response = sendLoginCourierRequest(credentials);

        response.then().assertThat().statusCode(404).body("message", equalTo("Учетная запись не найдена"));
    }
}