package ru.pet.project.shulzhenko.online.store.notification.service.exception;

import ru.pet.project.shulzhenko.online.store.common.core.exception.BaseException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

public class OrderNotificationException extends BaseException {
    /**
     * Конструктор исключения.
     *
     * @param errorType тип ошибки
     * @param args      аргументы для форматирования сообщения
     */
    public OrderNotificationException(ErrorType errorType, Object... args) {
        super(errorType, args);
    }
}
