package ru.praktikum.scooter.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.praktikum.scooter.config.ResponseField;
import ru.praktikum.scooter.model.Courier;
import ru.praktikum.scooter.model.CourierCredentials;

import java.net.HttpURLConnection;

import static io.restassured.RestAssured.given;

/**
 * Клиент курьера
 */
public class CourierClient extends ScooterRestClient {

    private static final String COURIER_PATH = "/api/v1/courier";
    private static final String LOGIN_PATH = COURIER_PATH + "/login";
    private static final String COURIER_BY_ID_PATH = COURIER_PATH + "/{id}";
    private static final String ID_PATH_PARAM = "id";

    @Step("Отправить запрос на создание курьера")
    public Response create(Courier courier) {
        return given()
                .spec(requestSpecification())
                .body(courier)
                .when()
                .post(COURIER_PATH);
    }

    @Step("Отправить запрос на авторизацию курьера")
    public Response login(CourierCredentials credentials) {
        return given()
                .spec(requestSpecification())
                .body(credentials)
                .when()
                .post(LOGIN_PATH);
    }

    @Step("Отправить запрос на удаление курьера с id {courierId}")
    public Response delete(int courierId) {
        return given()
                .spec(requestSpecification())
                .pathParam(ID_PATH_PARAM, courierId)
                .when()
                .delete(COURIER_BY_ID_PATH);
    }

    @Step("Удалить курьера, если он был создан")
    public void deleteIfExists(Courier courier) {
        if (courier == null) {
            return;
        }
        Response loginResponse = login(CourierCredentials.from(courier));
        if (loginResponse.statusCode() != HttpURLConnection.HTTP_OK) {
            return;
        }
        delete(loginResponse.path(ResponseField.ID));
    }
}
