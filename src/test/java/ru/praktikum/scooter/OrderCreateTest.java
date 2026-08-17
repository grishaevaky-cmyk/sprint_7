package ru.praktikum.scooter;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.praktikum.scooter.client.OrderClient;
import ru.praktikum.scooter.config.ResponseField;
import ru.praktikum.scooter.model.Order;
import ru.praktikum.scooter.model.ScooterColor;

import java.net.HttpURLConnection;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("API Яндекс.Самокат")
@Feature("Создание заказа")
public class OrderCreateTest {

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
    }

    @AfterEach
    public void tearDown() {
        orderClient.cancelIfExists(createdOrderTrack);
        createdOrderTrack = null;
    }

    @ParameterizedTest(name = "Цвет самоката: {0}")
    @MethodSource("scooterColorVariants")
    @DisplayName("Заказ создаётся с любым набором цветов: код 201 и track в теле ответа")
    public void orderCanBeCreatedWithAnyColorSet(List<ScooterColor> color) {
        Order order = new Order(FIRST_NAME, LAST_NAME, ADDRESS, METRO_STATION, PHONE, RENT_TIME,
                deliveryDate(), COMMENT, color);

        Response response = orderClient.create(order);

        checkStatusCode(response, HttpURLConnection.HTTP_CREATED);
        createdOrderTrack = response.path(ResponseField.TRACK);
        checkResponseContainsTrack(createdOrderTrack);
    }

    private static Stream<Arguments> scooterColorVariants() {
        return Stream.of(
                Arguments.of(List.of(ScooterColor.BLACK)),
                Arguments.of(List.of(ScooterColor.GREY)),
                Arguments.of(List.of(ScooterColor.BLACK, ScooterColor.GREY)),
                Arguments.of(Collections.emptyList()),
                Arguments.of((List<ScooterColor>) null));
    }

    private static String deliveryDate() {
        return LocalDate.now().plusDays(DELIVERY_DELAY_IN_DAYS).toString();
    }

    @Step("Проверить, что код ответа равен {expectedStatusCode}")
    private void checkStatusCode(Response response, int expectedStatusCode) {
        assertEquals(expectedStatusCode, response.statusCode(), "Неверный код ответа");
    }

    @Step("Проверить, что тело ответа содержит track")
    private void checkResponseContainsTrack(Integer track) {
        assertNotNull(track, "Тело ответа не содержит track");
        assertTrue(track > 0, "track должен быть положительным числом");
    }
}
