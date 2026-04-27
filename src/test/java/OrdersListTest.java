import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;

public class OrdersListTest {
    @Before
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }

    @Test
    public void ordersListTest() {
        ordersListResponseCheck(getOrdersList());
    }

    @Step("Get orders list")
    public Response getOrdersList() {
        Response response = given()
                .get("/api/v1/orders?limit=10&page=0");
        return response;
    }

    @Step("Check orders list response")
    public void ordersListResponseCheck(Response response) {
        response.then().assertThat()
                .statusCode(200)
                .body("orders", notNullValue());
    }


}
