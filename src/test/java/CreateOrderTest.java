import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;

@RunWith(Parameterized.class)
public class CreateOrderTest {

    private final File orderColourJson;

    public CreateOrderTest(File orderColourJson) {
        this.orderColourJson = orderColourJson;
    }

    @Before
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }

    static File blackJson = new File("src/test/resources/orderBlack.json");
    static File greyJson = new File("src/test/resources/orderGrey.json");
    static File twoColoursJson = new File("src/test/resources/order2Colours.json");
    static File noColourJson = new File("src/test/resources/orderNoColour.json");

    @Parameterized.Parameters(name = "Выбран файл: {0}")
    public static Object[][] getColour() {
        return new Object[][] {
                {blackJson},
                {greyJson},
                {twoColoursJson},
                {noColourJson}
        };
    }

    @Test
    public void createOrderTest() {
        Response response = createOrder();
        responseCheck(response);
        deleteOrder(response);
    }

    @Step("Create order")
    public Response createOrder() {
        Response response = given()
                .header("Content-type", "application/json")
                .body(orderColourJson)
                .when()
                .post("/api/v1/orders");
        return response;
    }

    @Step("Check response's code and body")
    public void responseCheck(Response response) {
        response.then().assertThat()
                .statusCode(201)
                .body("track", notNullValue());
    }

    @Step("Delete order")
    public void deleteOrder(Response response) {
        int track = response.then().extract().path("track");
        given()
                .header("Content-type", "application/json")
                .body("{\"track\": " + track + "}")
                .when()
                .put("/api/v1/orders/cancel");
    }
}
