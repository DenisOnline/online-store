package ru.pet.project.shulzhenko.online.store.common.core.util;

import lombok.Getter;

/**
 * Enum для хранения констант заголовков http запросов
 */
@Getter
public enum Headers {

    X_USER_ID_HEADER("X-User-Id"),
    CORRELATION_ID_HEADER("X-Correlation-Id"),
    CORRELATION_ID_MDC_KEY("correlationId");

    /**
     * Имя заголовка
     */
    private final String name;

    Headers(String name) {
        this.name = name;
    }
}