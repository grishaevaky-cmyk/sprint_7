package ru.praktikum.scooter.client;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.praktikum.scooter.model.Order;

import static io.restassured.RestAssured.given;

/**
 * Клиент  заказа
 */
public class OrderClient extends ScooterRestClient {

    private static final String ORDERS_PATH = "/api/v1/orders";
    private static final String CANCEL_PATH = ORDERS_PATH + "/cancel";
    private static final String TRACK_PARAM = "track";

    @Step("Отправить запрос на создание заказа")
    public Response create(Order order) {
        return given()
                .spec(requestSpecification())
                .body(order)
                .when()
                .post(ORDERS_PATH);
    }

    @Step("Отправить запрос на получение списка заказов")
    public Response getOrderList() {
        return given()
                .spec(requestSpecification())
                .when()
                .get(ORDERS_PATH);
    }

    @Step("Отправить запрос на отмену заказа с трек-номером {track}")
    public Response cancel(int track) {
        return given()
                .spec(requestSpecification())
                .queryParam(TRACK_PARAM, track)
                .when()
                .put(CANCEL_PATH);
    }

    @Step("Отменить заказ, если он был создан")
    public void cancelIfExists(Integer track) {
        if (track == null) {
            return;
        }
        cancel(track);
    }
}
