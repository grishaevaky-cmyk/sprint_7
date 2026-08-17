package ru.praktikum.scooter;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.praktikum.scooter.client.CourierClient;
import ru.praktikum.scooter.config.ErrorMessage;
import ru.praktikum.scooter.config.ResponseField;
import ru.praktikum.scooter.model.Courier;

import java.net.HttpURLConnection;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("API Яндекс.Самокат")
@Feature("Создание курьера")
public class CourierCreateTest {

    private static final String LOGIN_PREFIX = "courier";
    private static final int LOGIN_SUFFIX_LENGTH = 10;
    private static final String PASSWORD = "1234";
    private static final String FIRST_NAME = "saske";
    private static final String LOGIN_FIELD = "login";
    private static final String PASSWORD_FIELD = "password";

    private CourierClient courierClient;
    private Courier createdCourier;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
    }

    @AfterEach
    public void tearDown() {
        courierClient.deleteIfExists(createdCourier);
        createdCourier = null;
    }

    @Test
    @DisplayName("Курьера можно создать: код 201 и ok: true в теле ответа")
    public void courierCanBeCreated() {
        createdCourier = new Courier(randomLogin(), PASSWORD, FIRST_NAME);

        Response response = courierClient.create(createdCourier);

        checkStatusCode(response, HttpURLConnection.HTTP_CREATED);
        checkResponseContainsOkTrue(response);
    }

    @Test
    @DisplayName("Нельзя создать двух курьеров с одинаковым логином: код 409 и текст ошибки")
    public void courierWithDuplicateLoginCannotBeCreated() {
        createdCourier = new Courier(randomLogin(), PASSWORD, FIRST_NAME);
        courierClient.create(createdCourier);

        Response response = courierClient.create(createdCourier);

        checkStatusCode(response, HttpURLConnection.HTTP_CONFLICT);
        checkErrorMessage(response, ErrorMessage.LOGIN_ALREADY_USED);
    }

    @ParameterizedTest(name = "Без обязательного поля {0}")
    @MethodSource("couriersWithoutRequiredField")
    @DisplayName("Без обязательного поля курьер не создаётся: код 400 и текст ошибки")
    public void courierWithoutRequiredFieldCannotBeCreated(String missingFieldName, Courier courier) {
        Response response = courierClient.create(courier);

        checkStatusCode(response, HttpURLConnection.HTTP_BAD_REQUEST);
        checkErrorMessage(response, ErrorMessage.NOT_ENOUGH_DATA_TO_CREATE_ACCOUNT);
    }

    @Test
    @DisplayName("Курьер создаётся без поля firstName: код 201 и ok: true в теле ответа")
    @Description("Дефект: в документации поле firstName описано как обязательное, "
            + "но запрос без него успешно создаёт курьера")
    public void courierIsCreatedWithoutFirstName() {
        createdCourier = new Courier(randomLogin(), PASSWORD, null);

        Response response = courierClient.create(createdCourier);

        checkStatusCode(response, HttpURLConnection.HTTP_CREATED);
        checkResponseContainsOkTrue(response);
    }

    private static Stream<Arguments> couriersWithoutRequiredField() {
        return Stream.of(
                Arguments.of(LOGIN_FIELD, new Courier(null, PASSWORD, FIRST_NAME)),
                Arguments.of(PASSWORD_FIELD, new Courier(randomLogin(), null, FIRST_NAME)));
    }

    private static String randomLogin() {
        return LOGIN_PREFIX + UUID.randomUUID().toString().substring(0, LOGIN_SUFFIX_LENGTH);
    }

    @Step("Проверить, что код ответа равен {expectedStatusCode}")
    private void checkStatusCode(Response response, int expectedStatusCode) {
        assertEquals(expectedStatusCode, response.statusCode(), "Неверный код ответа");
    }

    @Step("Проверить, что тело ответа содержит ok: true")
    private void checkResponseContainsOkTrue(Response response) {
        Boolean ok = response.path(ResponseField.OK);
        assertNotNull(ok, "Тело ответа не содержит поле ok");
        assertTrue(ok, "Тело ответа не содержит ok: true");
    }

    @Step("Проверить, что тело ответа содержит ошибку {expectedMessage}")
    private void checkErrorMessage(Response response, String expectedMessage) {
        assertEquals(expectedMessage, response.path(ResponseField.MESSAGE), "Неверный текст ошибки");
    }
}
