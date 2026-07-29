package ru.pet.project.shulzhenko.online.store.common.core.exception;

import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

/**
 * Класс исключения для заказов.
 */
public class OrderException extends BaseException {
    /**
     * Конструктор исключения.
     *
     * @param errorType тип ошибки
     * @param args      аргументы для форматирования сообщения
     */
    public OrderException(ErrorType errorType, Object... args) {
        super(errorType, args);
    }
}
