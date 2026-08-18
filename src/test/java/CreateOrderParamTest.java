import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.Order;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

@RunWith(Parameterized.class)
public class CreateOrderParamTest {
    private final String baseUrl = "https://qa-scooter.praktikum-services.ru/";
    private final List<String> colors;

    public CreateOrderParamTest(List<String> colors) {
        this.colors = colors;
    }

    @Parameterized.Parameters(name = "Тест выбора цвета самоката: {0}")
    public static Object[][] getColorData() {
        return new Object[][]{
                {Arrays.asList("BLACK")},
                {Arrays.asList("GREY")},
                {Arrays.asList("BLACK", "GREY")},
                {Collections.emptyList()}
        };

    }


    @Step("Отправка запроса на создание заказа с набором цветов: {order.color}")
    public Response sendCreateOrderRequest(Order order) {
        return given()
                .filter(new AllureRestAssured())
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post("/api/v1/orders");
    }


    @Test
    @DisplayName("Параметризованное создание заказа с выбором цвета")
    public void createOrderWithDifferentColorOptions() {
        Order order = new Order(colors);
        Response response = sendCreateOrderRequest(order);

        response.then().assertThat().statusCode(201).body("track", notNullValue());
    }
}