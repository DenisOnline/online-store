package ru.pet.project.shulzhenko.online.store.common.core.exception;

import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

/**
 * Класс исключения для обработки ошибок связанных с пользователем.
 */
public class UserException extends BaseException {
    /**
     * Конструктор исключения.
     *
     * @param errorType тип ошибки
     * @param args      аргументы для форматирования сообщения
     */
    public UserException(ErrorType errorType, Object... args) {
        super(errorType, args);
    }
}
