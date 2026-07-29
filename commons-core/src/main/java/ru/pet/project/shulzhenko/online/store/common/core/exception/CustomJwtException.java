package ru.pet.project.shulzhenko.online.store.common.core.exception;

import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

/**
 * Класс исключения для обработки ошибок связанных с JWT токеном.
 */
public class CustomJwtException extends BaseException {

    /**
     * Конструктор исключения.
     *
     * @param errorType тип ошибки
     * @param args      аргументы для форматирования сообщения
     */
    public CustomJwtException(ErrorType errorType, Object... args) {
        super(errorType, args);
    }
}
