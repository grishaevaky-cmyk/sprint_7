package ru.praktikum.scooter;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.praktikum.scooter.client.OrderClient;
import ru.praktikum.scooter.config.ResponseField;
import ru.praktikum.scooter.model.Order;
import ru.praktikum.scooter.model.ScooterColor;

import java.net.HttpURLConnection;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Epic("API Яндекс.Самокат")
@Feature("Список заказов")
public class OrderListTest {

    private static final String FIRST_NAME = "Naruto";
    private static final String LAST_NAME = "Uchiha";
    private static final String ADDRESS = "Konoha, 142 apt.";
    private static final int METRO_STATION = 4;
    private static final String PHONE = "+7 800 355 35 35";
    private static final int RENT_TIME = 5;
    private static final int DELIVERY_DELAY_IN_DAYS = 1;
    private static final String COMMENT = "Saske, come back to Konoha";

    private OrderClient orderClient;
    private Integer createdOrderTrack;

    @BeforeEach
    public void setUp() {
        orderClient = new OrderClient();
        createdOrderTrack = createTestOrder();
    }

    @AfterEach
    public void tearDown() {
        orderClient.cancelIfExists(createdOrderTrack);
        createdOrderTrack = null;
    }

    @Test
    @DisplayName("Список заказов возвращается: код 200 и непустой список orders в теле ответа")
    public void orderListIsReturned() {
        Response response = orderClient.getOrderList();

        checkStatusCode(response, HttpURLConnection.HTTP_OK);
        checkResponseContainsOrderList(response);
    }

    @Step("Создать заказ для теста")
    private Integer createTestOrder() {
        Order order = new Order(FIRST_NAME, LAST_NAME, ADDRESS, METRO_STATION, PHONE, RENT_TIME,
                LocalDate.now().plusDays(DELIVERY_DELAY_IN_DAYS).toString(), COMMENT,
                List.of(ScooterColor.BLACK));
        Response response = orderClient.create(order);
        assertEquals(HttpURLConnection.HTTP_CREATED, response.statusCode(),
                "Не удалось подготовить тестовый заказ");
        return response.path(ResponseField.TRACK);
    }

    @Step("Проверить, что код ответа равен {expectedStatusCode}")
    private void checkStatusCode(Response response, int expectedStatusCode) {
        assertEquals(expectedStatusCode, response.statusCode(), "Неверный код ответа");
    }

    @Step("Проверить, что тело ответа содержит непустой список заказов")
    private void checkResponseContainsOrderList(Response response) {
        List<Map<String, Object>> orders = response.path(ResponseField.ORDERS);
        assertNotNull(orders, "Тело ответа не содержит список orders");
        assertFalse(orders.isEmpty(), "Список заказов пустой");
    }
}
