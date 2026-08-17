package ru.praktikum.scooter;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.praktikum.scooter.client.CourierClient;
import ru.praktikum.scooter.config.ErrorMessage;
import ru.praktikum.scooter.config.ResponseField;
import ru.praktikum.scooter.model.Courier;
import ru.praktikum.scooter.model.CourierCredentials;

import java.net.HttpURLConnection;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("API Яндекс.Самокат")
@Feature("Логин курьера")
public class CourierLoginTest {

    private static final String LOGIN_PREFIX = "courier";
    private static final int LOGIN_SUFFIX_LENGTH = 10;
    private static final String PASSWORD = "1234";
    private static final String FIRST_NAME = "saske";
    private static final String WRONG_PASSWORD = "4321";
    private static final String EMPTY_VALUE = "";

    private CourierClient courierClient;
    private Courier courier;

    @BeforeEach
    public void setUp() {
        courierClient = new CourierClient();
        courier = createTestCourier();
    }

    @AfterEach
    public void tearDown() {
        courierClient.deleteIfExists(courier);
        courier = null;
    }

    @Test
    @DisplayName("Курьер может авторизоваться: код 200 и id в теле ответа")
    public void courierCanLogin() {
        Response response = courierClient.login(CourierCredentials.from(courier));

        checkStatusCode(response, HttpURLConnection.HTTP_OK);
        checkResponseContainsId(response);
    }

    @Test
    @DisplayName("Авторизация с неверным паролем: код 404 и текст ошибки")
    public void loginWithWrongPasswordReturnsNotFound() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), WRONG_PASSWORD);

        Response response = courierClient.login(credentials);

        checkStatusCode(response, HttpURLConnection.HTTP_NOT_FOUND);
        checkErrorMessage(response, ErrorMessage.ACCOUNT_NOT_FOUND);
    }

    @Test
    @DisplayName("Авторизация с неверным логином: код 404 и текст ошибки")
    public void loginWithWrongLoginReturnsNotFound() {
        CourierCredentials credentials = new CourierCredentials(randomLogin(), courier.getPassword());

        Response response = courierClient.login(credentials);

        checkStatusCode(response, HttpURLConnection.HTTP_NOT_FOUND);
        checkErrorMessage(response, ErrorMessage.ACCOUNT_NOT_FOUND);
    }

    @Test
    @DisplayName("Авторизация несуществующего курьера: код 404 и текст ошибки")
    public void loginOfNonExistentCourierReturnsNotFound() {
        CourierCredentials credentials = new CourierCredentials(randomLogin(), PASSWORD);

        Response response = courierClient.login(credentials);

        checkStatusCode(response, HttpURLConnection.HTTP_NOT_FOUND);
        checkErrorMessage(response, ErrorMessage.ACCOUNT_NOT_FOUND);
    }

    @Test
    @DisplayName("Авторизация без поля login: код 400 и текст ошибки")
    public void loginWithoutLoginFieldReturnsBadRequest() {
        CourierCredentials credentials = new CourierCredentials(null, courier.getPassword());

        Response response = courierClient.login(credentials);

        checkStatusCode(response, HttpURLConnection.HTTP_BAD_REQUEST);
        checkErrorMessage(response, ErrorMessage.NOT_ENOUGH_DATA_TO_LOGIN);
    }

    @Test
    @DisplayName("Авторизация с пустым паролем: код 400 и текст ошибки")
    public void loginWithEmptyPasswordReturnsBadRequest() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), EMPTY_VALUE);

        Response response = courierClient.login(credentials);

        checkStatusCode(response, HttpURLConnection.HTTP_BAD_REQUEST);
        checkErrorMessage(response, ErrorMessage.NOT_ENOUGH_DATA_TO_LOGIN);
    }

    @Test
    @Disabled("Дефект: запрос без поля password не отвечает и завершается таймаутом (504) вместо 400")
    @DisplayName("Авторизация без поля password: код 400 и текст ошибки")
    @Description("Ожидаем 400 Недостаточно данных для входа. Фактически сервис не отвечает "
            + "и запрос завершается ошибкой 504 Service unavailable, поэтому тест отключён")
    public void loginWithoutPasswordFieldReturnsBadRequest() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), null);

        Response response = courierClient.login(credentials);

        checkStatusCode(response, HttpURLConnection.HTTP_BAD_REQUEST);
        checkErrorMessage(response, ErrorMessage.NOT_ENOUGH_DATA_TO_LOGIN);
    }

    private static String randomLogin() {
        return LOGIN_PREFIX + UUID.randomUUID().toString().substring(0, LOGIN_SUFFIX_LENGTH);
    }

    @Step("Создать курьера для теста")
    private Courier createTestCourier() {
        Courier testCourier = new Courier(randomLogin(), PASSWORD, FIRST_NAME);
        Response response = courierClient.create(testCourier);
        assertEquals(HttpURLConnection.HTTP_CREATED, response.statusCode(),
                "Не удалось подготовить тестового курьера");
        return testCourier;
    }

    @Step("Проверить, что код ответа равен {expectedStatusCode}")
    private void checkStatusCode(Response response, int expectedStatusCode) {
        assertEquals(expectedStatusCode, response.statusCode(), "Неверный код ответа");
    }

    @Step("Проверить, что тело ответа содержит id курьера")
    private void checkResponseContainsId(Response response) {
        Integer courierId = response.path(ResponseField.ID);
        assertNotNull(courierId, "Тело ответа не содержит id");
        assertTrue(courierId > 0, "id курьера должен быть положительным числом");
    }

    @Step("Проверить, что тело ответа содержит ошибку {expectedMessage}")
    private void checkErrorMessage(Response response, String expectedMessage) {
        assertEquals(expectedMessage, response.path(ResponseField.MESSAGE), "Неверный текст ошибки");
    }
}
