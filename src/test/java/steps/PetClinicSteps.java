package steps;

import io.cucumber.java.ru.Дано;
import io.cucumber.java.ru.Когда;
import io.cucumber.java.ru.Тогда;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Assert;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class PetClinicSteps {

    private Response response;
    private Integer ownerId;
    private Integer petId;
    private String description = "Surgery - vetId: 1";
    private String dateTime = "2026-06-30";

    @Дано("система PetClinic REST API")
    public void systemReady() {
        RestAssured.baseURI = "http://localhost:9966/petclinic/api";
    }

    @Дано("создан владелец")
    public void createOwner() {
        String ownerJson = "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"address\":\"123 Main St\",\"city\":\"New York\",\"telephone\":\"1234567890\"}";
        ownerId = given()
                .auth().basic("admin", "admin")
                .contentType("application/json")
                .body(ownerJson)
                .post("/owners")
                .then()
                .statusCode(201)
                .extract().jsonPath().getInt("id");
    }

    @Дано("создан питомец")
    public void createPet() {
        String petTypeJson = "{\"name\":\"Dog\"}";
        Integer petTypeId = given()
                .auth().basic("admin", "admin")
                .contentType("application/json")
                .body(petTypeJson)
                .post("/pettypes")
                .then()
                .statusCode(201)
                .extract().jsonPath().getInt("id");

        String petJson = String.format(
                "{\"name\":\"Buddy\",\"birthDate\":\"2020-01-01\",\"type\":{\"id\":%d,\"name\":\"Dog\"}}",
                petTypeId);
        petId = given()
                .auth().basic("admin", "admin")
                .contentType("application/json")
                .body(petJson)
                .post("/owners/" + ownerId + "/pets")
                .then()
                .statusCode(201)
                .extract().jsonPath().getInt("id");
    }

    @Дано("текущая дата и время 2026-06-30T10:00:00")
    public void setDateTime() {
        // уже установлено
    }

    @Дано("описание визита Surgery - vetId: 1")
    public void setDescription() {
        // уже установлено
    }

    @Дано("несуществующий питомец")
    public void nonExistentPet() {
        // ничего не делаем
    }

    @Дано("для этого питомца ранее был создан визит")
    public void previouslyCreatedVisit() {
        String visitJson = String.format(
                "{\"date\":\"%s\",\"description\":\"%s\"}",
                dateTime, description);
        given()
                .auth().basic("admin", "admin")
                .contentType("application/json")
                .body(visitJson)
                .post("/owners/" + ownerId + "/pets/" + petId + "/visits")
                .then()
                .statusCode(201);
    }

    @Когда("я отправляю запрос на создание визита")
    public void sendCreateVisit() {
        String visitJson = String.format(
                "{\"date\":\"%s\",\"description\":\"%s\"}",
                dateTime, description);
        response = given()
                .auth().basic("admin", "admin")
                .contentType("application/json")
                .body(visitJson)
                .post("/owners/" + ownerId + "/pets/" + petId + "/visits");
    }

    @Когда("я отправляю запрос на создание визита для несуществующего питомца")
    public void sendCreateVisitForInvalidPet() {
        String visitJson = "{\"date\":\"2026-06-30\",\"description\":\"Тестовый визит\"}";
        response = given()
                .auth().basic("admin", "admin")
                .contentType("application/json")
                .body(visitJson)
                .post("/owners/" + ownerId + "/pets/9999/visits");
    }

    @Когда("я запрашиваю список всех визитов для питомца")
    public void requestVisitsForPet() {
        response = given()
                .auth().basic("admin", "admin")
                .get("/visits?petId=" + petId);
    }

    @Тогда("сервер возвращает статус-код 201")
    public void verifyStatusCode201() {
        response.then().statusCode(201);
    }

    @Тогда("сервер возвращает статус-код 404")
    public void verifyStatusCode404() {
        response.then().statusCode(404);
    }

    @Тогда("сервер возвращает статус-код 200")
    public void verifyStatusCode200() {
        response.then().statusCode(200);
    }

    @Тогда("визит сохранён в системе")
    public void verifyVisitSaved() {
        Response check = given()
                .auth().basic("admin", "admin")
                .get("/visits?petId=" + petId);
        check.then().statusCode(200);
        String body = check.body().asString();
        Assert.assertTrue(body.contains(description));
    }

    @Тогда("сообщение об ошибке указывает, что питомец не найден")
    public void verifyErrorMessage() {
        String body = response.body().asString();
        Assert.assertTrue(body.contains("not found") || body.contains("DataIntegrityViolationException"));
    }

    @Тогда("в полученном списке присутствует визит с описанием Surgery - vetId: 1")
    public void verifyVisitDescription() {
        String body = response.body().asString();
        Assert.assertTrue(body.contains("Surgery - vetId: 1"));
    }

    @Тогда("дата визита соответствует 2026-06-30T10:00:00")
    public void verifyVisitDate() {
        response.then().body("find { it.description == 'Surgery - vetId: 1' }.date", containsString("2026-06-30"));
    }
}