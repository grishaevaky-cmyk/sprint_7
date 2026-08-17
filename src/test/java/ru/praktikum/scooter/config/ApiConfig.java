package ru.praktikum.scooter.config;

public final class ApiConfig {

    public static final String BASE_URI_PROPERTY = "baseUri";
    public static final String DEFAULT_BASE_URI = "https://qa-scooter.praktikum-services.ru";

    private ApiConfig() {
    }

    public static String baseUri() {
        return System.getProperty(BASE_URI_PROPERTY, DEFAULT_BASE_URI);
    }
}
