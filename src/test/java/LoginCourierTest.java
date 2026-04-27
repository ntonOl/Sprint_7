import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class LoginCourierTest {

    @Before
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }

    @Test
    public void loginCourierTest() {
        createCourier();
        successLoginResponseCheck(loginNewCourier());
        deleteNewCourier(loginToGetCourierId());
    }

    @Test
    public void loginWrongLoginTest() {
        createCourier();
        wrongFieldLoginResponseCheck(loginWrongLogin());
        deleteNewCourier(loginToGetCourierId());
    }

    @Test
    public void loginWrongPasswordTest() {
        createCourier();
        wrongFieldLoginResponseCheck(loginWrongPassword());
        deleteNewCourier(loginToGetCourierId());
    }

    @Test
    public void loginWrongLogAndPasTest() {
        createCourier();
        wrongFieldLoginResponseCheck(loginWrongLogAndPas());
        deleteNewCourier(loginToGetCourierId());
    }

    @Test
    public void loginWithoutLogTest() {
        createCourier();
        oneFieldLoginResponseCheck(loginWithoutLogin());
        deleteNewCourier(loginToGetCourierId());
    }

    @Test
    public void loginWithoutPasTest() {
        createCourier();
        oneFieldLoginResponseCheck(loginWithoutPassword());
        deleteNewCourier(loginToGetCourierId());
    }

    @Step("Create new courier")
    public void createCourier() {
        File logPasNameJson = new File("src/test/resources/courier1LogPasName.json");
        given()
                .header("Content-type", "application/json")
                .body(logPasNameJson)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Login new courier")
    public Response loginNewCourier() {
        File logPasJson = new File("src/test/resources/courier1LogPas.json");
        Response response = given()
                .header("Content-type", "application/json")
                .body(logPasJson)
                .when()
                .post("/api/v1/courier/login");
        return response;
    }

    @Step("Check response's body and code after login new courier")
    public void successLoginResponseCheck(Response response) {
        response.then()
                .assertThat()
                .body("id", notNullValue())
                .statusCode(200);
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

    @Step("Login with wrong login")
    public Response loginWrongLogin() {
        File wrongLogJson = new File("src/test/resources/wrongCourier1Log.json");
        Response response = given()
                .header("Content-type", "application/json")
                .body(wrongLogJson)
                .when()
                .post("/api/v1/courier/login");
        return response;
    }

    @Step("Login with wrong password")
    public Response loginWrongPassword() {
        File wrongPasJson = new File("src/test/resources/wrongCourier1Pas.json");
        Response response = given()
                .header("Content-type", "application/json")
                .body(wrongPasJson)
                .when()
                .post("/api/v1/courier/login");
        return response;
    }

    @Step("Check response's body and code after login with wrong field")
    public void wrongFieldLoginResponseCheck(Response response) {
        response.then()
                .assertThat()
                .body("message", equalTo("Учетная запись не найдена"))
                .statusCode(404);
    }

    @Step("Login with wrong login and password")
    public Response loginWrongLogAndPas() {
        File wrongLogPasJson = new File("src/test/resources/wrongCourier1LogPas.json");
        Response response = given()
                .header("Content-type", "application/json")
                .body(wrongLogPasJson)
                .when()
                .post("/api/v1/courier/login");
        return response;
    }

    @Step("Login without password")
    public Response loginWithoutPassword() {
        File noPasJson = new File("src/test/resources/courier1Log.json");
        Response response = given()
                .header("Content-type", "application/json")
                .body(noPasJson)
                .when()
                .post("/api/v1/courier/login");
        return response;
    }

    @Step("Login without login")
    public Response loginWithoutLogin() {
        File noLogJson = new File("src/test/resources/courier1Pas.json");
        Response response = given()
                .header("Content-type", "application/json")
                .body(noLogJson)
                .when()
                .post("/api/v1/courier/login");
        return response;
    }

    @Step("Check response's body and code after login without 1 field")
    public void oneFieldLoginResponseCheck(Response response) {
        response.then()
                .assertThat()
                .body("message", equalTo("Недостаточно данных для входа"))
                .statusCode(400);
    }



}
