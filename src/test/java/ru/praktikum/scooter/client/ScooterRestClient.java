package ru.praktikum.scooter.client;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import ru.praktikum.scooter.config.ApiConfig;

/**
 * Базовый клиент
 */
public abstract class ScooterRestClient {

    protected RequestSpecification requestSpecification() {
        return new RequestSpecBuilder()
                .setBaseUri(ApiConfig.baseUri())
                .setContentType(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .build();
    }
}
