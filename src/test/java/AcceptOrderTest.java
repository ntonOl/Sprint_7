import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;

public class AcceptOrderTest {

    private File orderJson = new File("src/test/resources/orderBlack.json");

    @Before
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }

    @After
    public void deleteCourier() {
        deleteCourier(loginToGetCourierId());
    }

    @Test
    public void acceptOrderSucceedTest() {
        addCourier();
        int track = createOrderToGetTrack();
        responseCheck(acceptOrder(getOrderId(track), loginToGetCourierId()));
        deleteOrder(track);
    }

    @Test
    public void acceptOrderNoCourierIdTest() {
        addCourier();
        int track = createOrderToGetTrack();
        responseCheckNoId(acceptOrderNoCourierId(getOrderId(track)));
        deleteOrder(track);
    }

    @Test
    public void acceptOrderNoOrderIdTest() {
        addCourier();
        int track = createOrderToGetTrack();
        responseCheckNoId(acceptOrderNoOrderId(loginToGetCourierId()));
        deleteOrder(track);
    }

    @Test
    public void acceptOrderWrongCourierIdTest() {
        addCourier();
        int track = createOrderToGetTrack();
        responseCheckWrongCourierId(acceptOrderWrongCourierId(getOrderId(track)));
        deleteOrder(track);
    }

    @Test
    public void acceptOrderWrongOrderIdTest() {
        addCourier();
        int track = createOrderToGetTrack();
        responseCheckWrongOrderId(acceptOrderWrongOrderId(loginToGetCourierId()));
        deleteOrder(track);
    }

    @Step("Create courier")
    public void addCourier() {
        File logPasNameJson = new File("src/test/resources/courier1LogPasName.json");
        given()
                .header("Content-type", "application/json")
                .body(logPasNameJson)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Login to get courier's id")
    public int loginToGetCourierId() {
        File logPasJson = new File("src/test/resources/courier1LogPas.json");
        int id = given()
                .header("Content-type", "application/json")
                .body(logPasJson)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .extract()
                .path("id");
        return id;
    }

    @Step("Delete courier")
    public void deleteCourier(int id) {
        given()
                .header("Content-type", "application/json")
                .body("{\"id\": " + id + "}")
                .when()
                .delete("/api/v1/courier/{id}", id);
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
        given()
                .header("Content-type", "application/json")
                .body("{\"track\": " + track + "}")
                .when()
                .put("/api/v1/orders/cancel");
    }

    @Step("Get order id")
    public int getOrderId(int track) {
        int id = given()
                .queryParam("t", track)
                .get("/api/v1/orders/track")
                .then().extract().path("order.id");
        return id;
    }

    @Step("Accept order succeed")
    public Response acceptOrder(int orderId, int courierId) {
        Response response = given()
                .queryParam("courierId", courierId)
                .put("/api/v1/orders/accept/{id}", orderId);
        return response;
    }

    @Step("Accept order without courier's id")
    public Response acceptOrderNoCourierId(int orderId) {
        Response response = given()
                .put("/api/v1/orders/accept/{id}", orderId);
        return response;
    }

    @Step("Accept order without order's id")
    public Response acceptOrderNoOrderId(int courierId) {
        Response response = given()
                .queryParam("courierId", courierId)
                .put("/api/v1/orders/accept");
        return response;
    }

    @Step("Accept order with wrong courier's id")
    public Response acceptOrderWrongCourierId(int orderId) {
        Response response = given()
                .queryParam("courierId", 0)
                .put("/api/v1/orders/accept/{id}", orderId);
        return response;
    }

    @Step("Accept order with wrong order's id")
    public Response acceptOrderWrongOrderId(int courierId) {
        Response response = given()
                .queryParam("courierId", courierId)
                .put("/api/v1/orders/accept/0");
        return response;
    }

    @Step("Check successful response's code and body")
    public void responseCheck(Response response) {
        response.then().assertThat()
                .statusCode(200)
                .body("ok", equalTo(true));
    }

    @Step("Check response's code and body without courier's or order's id")
    public void responseCheckNoId(Response response) {
        response.then().assertThat()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Step("Check response's code and body with wrong courier's id")
    public void responseCheckWrongCourierId(Response response) {
        response.then().assertThat()
                .statusCode(404)
                .body("message", equalTo("Курьера с таким id не существует"));
    }

    @Step("Check response's code and body with wrong order's id")
    public void responseCheckWrongOrderId(Response response) {
        response.then().assertThat()
                .statusCode(404)
                .body("message", equalTo("Заказа с таким id не существует"));
    }

}
