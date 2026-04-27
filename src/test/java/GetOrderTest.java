import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class GetOrderTest {

    private File orderJson = new File("src/test/resources/orderBlack.json");

    @Before
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }

    @Test
    public void getOrderSucceedTest() {
        int track = createOrderToGetTrack();
        getOrderSucceedCheck(getOrder(track));
        deleteOrder(track);
    }

    @Test
    public void getNoTrackOrderTest() {
        int track = createOrderToGetTrack();
        getNoTrackOrderCheck(getNoTrackOrder());
        deleteOrder(track);
    }

    @Test
    public void getWrongTrackOrderTest() {
        int track = createOrderToGetTrack();
        getWrongTrackOrderCheck(getWrongTrackOrder());
        deleteOrder(track);
    }

    @Step("Create order to get track")
    public int createOrderToGetTrack() {
        int track = given()
                .header("Content-type", "application/json")
                .body(orderJson)
                .when()
                .post("/api/v1/orders")
                .then().extract().path("track");;
        return track;
    }

    @Step("Delete order")
    public void deleteOrder(int track) {
        given().header("Content-type", "application/json")
                .body("{\"track\": " + track + "}")
                .when()
                .put("/api/v1/orders/cancel");
    }

    @Step("Get order succeed")
    public Response getOrder(int track) {
        Response response = given()
                .queryParam("t", track)
                .get("/api/v1/orders/track");
        return response;
    }

    @Step("Get order without track")
    public Response getNoTrackOrder() {
        Response response = given()
                .get("/api/v1/orders/track");
        return response;
    }

    @Step("Get order with wrong track")
    public Response getWrongTrackOrder() {
        Response response = given()
                .queryParam("t", 0)
                .get("/api/v1/orders/track");
        return response;
    }

    @Step("Check successful get order response")
    public void getOrderSucceedCheck(Response response) {
        response.then()
                .assertThat()
                .statusCode(200)
                .body("order", notNullValue());
    }

    @Step("Check get order response without track")
    public void getNoTrackOrderCheck(Response response) {
        response.then()
                .assertThat()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Step("Check get order response with wrong track")
    public void getWrongTrackOrderCheck(Response response) {
        response.then()
                .assertThat()
                .statusCode(404)
                .body("message", equalTo("Заказ не найден"));
    }
}
