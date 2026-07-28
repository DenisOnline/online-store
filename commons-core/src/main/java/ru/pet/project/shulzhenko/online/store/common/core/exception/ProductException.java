package ru.pet.project.shulzhenko.online.store.common.core.exception;

import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

/**
 * Класс исключения для обработки ошибок при работе с продуктами.
 */
public class ProductException extends BaseException {

    /**
     * Конструктор исключения.
     *
     * @param errorType тип ошибки
     * @param args      аргументы для форматирования сообщения
     */
    public ProductException(ErrorType errorType, Object... args) {
        super(errorType, args);
    }
}
