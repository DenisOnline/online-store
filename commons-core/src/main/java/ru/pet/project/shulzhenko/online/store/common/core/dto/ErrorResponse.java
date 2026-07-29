package ru.pet.project.shulzhenko.online.store.common.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

/**
 * Унифицированный ответ об ошибке
 */
@Getter
@Builder
@AllArgsConstructor
public class ErrorResponse {

    /**
     * Код ошибки
     */
    private String code;
    /**
     * Сообщение об ошибке
     */
    private String message;
    /**
     * Статус ошибки
     */
    private final int status;
    /**
     * URI запроса, в котором произошла ошибка
     */
    private String path;
    /**
     * Время возникновения ошибки
     */
    private Instant timestamp;
}