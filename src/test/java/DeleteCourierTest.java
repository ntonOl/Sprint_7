import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;

public class DeleteCourierTest {
    @Before
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }

    @After
    public void deleteCourier() {
        deleteCourier(loginToGetCourierId());
    }

    @Test
    public void deleteCourierTest() {
        addCourier();
        successCodeBodyCheck(deleteCourier(loginToGetCourierId()));
    }

    @Test
    public void deleteCourierWithoutBodyIdTest() {
        addCourier();
        noIdCodeBodyCheck(deleteCourierWithoutBodyId(loginToGetCourierId()));
    }

    @Test
    public void deleteCourierWithoutUrlIdTest() {
        addCourier();
        noIdCodeBodyCheck(deleteCourierWithoutUrlId(loginToGetCourierId()));
    }

    @Test
    public void deleteCourierWithoutAllIdTest() {
        addCourier();
        noIdCodeBodyCheck(deleteCourierWithoutAllId());
    }

    @Test
    public void deleteCourierNonExistentIdTest() {
        addCourier();
        nonExistentIdCodeBodyCheck(deleteCourierNonExistentId());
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
    public String loginToGetCourierId() {
        File logPasJson = new File("src/test/resources/courier1LogPas.json");
        try {
            String id = given()
                    .header("Content-type", "application/json")
                    .body(logPasJson)
                    .when()
                    .post("/api/v1/courier/login")
                    .then()
                    .extract()
                    .path("id").toString();
            return id;
        } catch (NullPointerException exception) {
            return "нет id";
        }
    }

    @Step("Delete courier")
    public Response deleteCourier(String id) {
        Response response = given()
                .header("Content-type", "application/json")
                .body("{\"id\": " + id + "}")
                .when()
                .delete("/api/v1/courier/{id}", id);
        return response;
    }

    @Step("Check response's code and body after successful delete")
    public void successCodeBodyCheck(Response response) {
        response.then().assertThat().statusCode(200)
                .body("ok", equalTo(true));
    }

    @Step("Delete courier without id in body")
    public Response deleteCourierWithoutBodyId(String id) {
        Response response = given()
                .header("Content-type", "application/json")
                .body("{\"id\": \"\"}")
                .when()
                .delete("/api/v1/courier/{id}", id);
        return response;
    }

    @Step("Delete courier without id in url")
    public Response deleteCourierWithoutUrlId(String id) {
        Response response = given()
                .header("Content-type", "application/json")
                .body("{\"id\": " + id + "}")
                .when()
                .delete("/api/v1/courier");
        return response;
    }

    @Step("Delete courier without id everywhere")
    public Response deleteCourierWithoutAllId() {
        Response response = given()
                .header("Content-type", "application/json")
                .body("{\"id\": \"\"}")
                .when()
                .delete("/api/v1/courier");
        return response;
    }

    @Step("Check response's code and body after try delete without id")
    public void noIdCodeBodyCheck(Response response) {
        response.then().assertThat().statusCode(400)
                .body("message", equalTo("Недостаточно данных для удаления курьера"));
    }

    @Step("Delete courier with non-existent id")
    public Response deleteCourierNonExistentId() {
        Response response = given()
                .header("Content-type", "application/json")
                .body("{\"id\": \"0\"}")
                .when()
                .delete("/api/v1/courier/0");
        return response;
    }

    @Step("Check response's code and body after try delete with non-existent id")
    public void nonExistentIdCodeBodyCheck(Response response) {
        response.then().assertThat().statusCode(404)
                .body("message", equalTo("Курьера с таким id нет"));
    }





}
