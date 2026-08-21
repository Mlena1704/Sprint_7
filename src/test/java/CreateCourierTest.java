import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.BaseSpec;
import models.Courier;
import models.CourierCredentials;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CreateCourierTest {
    private String login;
    private String password;
    private int courierId;

    @Before
    public void setUp() {
        login = RandomStringUtils.randomAlphanumeric(8);
        password = RandomStringUtils.randomAlphanumeric(8);
        courierId = 0;
    }

    @After
    public void tearDown() {
        Response loginResponse = sendLoginCourierRequest(new CourierCredentials(login, password));
        if (loginResponse.getStatusCode() == 200) {
            int courierId = loginResponse.path("id");
            deleteCourier(courierId);
        }
    }


    @Step("Создание курьера с логином {courier.login}")
    public Response sendCreateCourierRequest(Courier courier) {
        return given()
                .filter(new AllureRestAssured())
                .spec(BaseSpec.getRequestSpec())
                .body(courier)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Авторизация курьера с логином {credentials.login}")
    public Response sendLoginCourierRequest(CourierCredentials credentials) {
        return given()
                .filter(new AllureRestAssured())
                .spec(BaseSpec.getRequestSpec())
                .body(credentials)
                .when()
                .post("/api/v1/courier/login");
    }

    @Step("Удаление курьера с ID: {id}")
    public void deleteCourier(int id) {
        given()
                .filter(new AllureRestAssured())
                .spec(BaseSpec.getRequestSpec())
                .when()
                .delete("/api/v1/courier/" + id);
    }


    @Test
    @DisplayName("Курьера можно создать")
    public void courierCanBeCreated() {
        Courier courier = new Courier(login, password, "Тест");

        Response response = sendCreateCourierRequest(courier);
        response.then().assertThat().statusCode(201).body("ok", is(true));

        Response loginResponse = sendLoginCourierRequest(new CourierCredentials(login, password));
        if (loginResponse.getStatusCode() == 200) {
            courierId = loginResponse.path("id");
        }
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    public void cannotCreateTwoIdenticalCouriers() {
        Courier courier = new Courier(login, password, "Тест");

        sendCreateCourierRequest(courier); // Первый раз создался успешно

        Response response = sendCreateCourierRequest(courier);
        response.then().assertThat().statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));

        Response loginResponse = sendLoginCourierRequest(new CourierCredentials(login, password));
        if (loginResponse.getStatusCode() == 200) {
            courierId = loginResponse.path("id");
        }
    }

    @Test
    @DisplayName("Нельзя создать курьера без пароля")
    public void cannotCreateCourierWithoutPassword() {
        Courier courier = new Courier(login, "", "Тест");

        Response response = sendCreateCourierRequest(courier);
        response.then().assertThat().statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Нельзя создать курьера без логина")
    public void cannotCreateCourierWithoutLogin() {
        Courier courier = new Courier("", password,  "Тест");

        Response response = sendCreateCourierRequest(courier);
        response.then().assertThat().statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}
