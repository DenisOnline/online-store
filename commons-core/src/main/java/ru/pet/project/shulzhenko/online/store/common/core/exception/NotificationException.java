package ru.pet.project.shulzhenko.online.store.common.core.exception;

import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

public class NotificationException extends BaseException {
    /**
     * Конструктор исключения.
     *
     * @param errorType тип ошибки
     * @param args      аргументы для форматирования сообщения
     */
    public NotificationException(ErrorType errorType, Object... args) {
        super(errorType, args);
    }

    public NotificationException(String message) {
        super(ErrorType.valueOf(message));
    }
}
