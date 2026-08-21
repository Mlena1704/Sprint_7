import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import models.BaseSpec;
import org.junit.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class GetOrderListTest {

    @Step("Отправка GET-запроса на получение списка всех заказов")
    public Response sendGetOrderListRequest() {
        return given()
                .filter(new AllureRestAssured())
                .spec(BaseSpec.getRequestSpec())
                .when()
                .get("/api/v1/orders");
    }


    @Test
    @DisplayName("Получение списка заказов")
    public void getOrderListReturnsOrders() {
        Response response = sendGetOrderListRequest();

        response.then().assertThat().statusCode(200)
                .body("orders", isA(java.util.List.class))
                .body("orders", not(empty()));
    }

}