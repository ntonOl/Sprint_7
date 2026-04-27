import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;

public class CreateCourierTest {

    @Before
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }

    @Test
    public void createCourierTest() {
        codeAndBodyCheck(sendPostRequestToCreateCourier());
        deleteNewCourier(loginToGetCourierId());
    }

    @Test
    public void create2SameCouriersTest() {
        try {
            sendPostRequestToCreateCourier();
            secondSameCourierErrorCheck(sendPostRequestToCreateCourier());
        } finally {
            deleteNewCourier(loginToGetCourierId());
        }
    }

    @Test
    public void addCourierWithoutPassTest() {
        courierWithoutFieldErrorCheck(createCourierWithoutPass());
    }

    @Test
    public void addCourierWithoutLoginTest() {
        courierWithoutFieldErrorCheck(createCourierWithoutLogin());
    }

    @Test
    public void addCourierWithoutNameTest() {
        courierWithoutFieldErrorCheck(createCourierWithoutName());
    }

    @Test
    public void addCourierWithSameLogTest() {
        try {
            sendPostRequestToCreateCourier();
            secondSameCourierErrorCheck(addCourierWithSameLogin());
        } finally {
            deleteNewCourier(loginToGetCourierId());
        }
    }

    @Step("Send POST request to /api/v1/courier")
    public Response sendPostRequestToCreateCourier() {
        File logPasNameJson = new File("src/test/resources/courier1LogPasName.json");

        Response response = given()
                .header("Content-type", "application/json")
                .body(logPasNameJson)
                .when()
                .post("/api/v1/courier");
        return response;
    }

    @Step("Check answer's code and body")
    public void codeAndBodyCheck(Response response) {
        response.then().assertThat().body("ok", equalTo(true))
                .statusCode(201);
    }

    @Step("Login to get courier's id")
    public String loginToGetCourierId() {
        File logPasJson = new File("src/test/resources/courier1LogPas.json");

        String id = given()
                .header("Content-type", "application/json")
                .body(logPasJson)
                .when()
                .post("/api/v1/courier/login")
                .then()
                .extract()
                .path("id").toString();
        return id;
    }

    @Step("Delete created courier")
    public void deleteNewCourier(String id) {
        given()
                .header("Content-type", "application/json")
                .body("{\"id\": " + id + "}")
                .when()
                .delete("/api/v1/courier/{id}", id);
    }

    @Step("Check error when try to create 2 same couriers")
    public void secondSameCourierErrorCheck(Response response) {
        response.then().assertThat().body("message", equalTo("Этот логин уже используется"))
                .statusCode(409);
    }

    @Step("Try create courier without password")
    public Response createCourierWithoutPass() {
        File logNameJson = new File("src/test/resources/courier1LogName.json");

        Response response = given()
                .header("Content-type", "application/json")
                .body(logNameJson)
                .when()
                .post("/api/v1/courier");
        return response;
    }

    @Step("Try create courier without login")
    public Response createCourierWithoutLogin() {
        File pasNameJson = new File("src/test/resources/courier1PasName.json");

        Response response = given()
                .header("Content-type", "application/json")
                .body(pasNameJson)
                .when()
                .post("/api/v1/courier");
        return response;
    }

    @Step("Try create courier without name")
    public Response createCourierWithoutName() {
        File logPasJson = new File("src/test/resources/courier1LogPas.json");

        Response response = given()
                .header("Content-type", "application/json")
                .body(logPasJson)
                .when()
                .post("/api/v1/courier");
        return response;
    }

    @Step("Check response after try to create courier without 1 field")
    public void courierWithoutFieldErrorCheck(Response response) {
        response.then().assertThat().body("message", equalTo("Недостаточно данных для создания учетной записи"))
                .statusCode(400);
    }

    @Step("Create courier with same login, but another pass and name")
    public Response addCourierWithSameLogin() {
        File sameLogJson = new File("src/test/resources/courier1SameLog.json");
        Response response = given()
                .header("Content-type", "application/json")
                .body(sameLogJson)
                .when()
                .post("/api/v1/courier");
        return response;
    }
}
