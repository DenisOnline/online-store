package ru.pet.project.shulzhenko.online.store.common.core.exception;

import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

public class ProcessedEventException extends BaseException {
    /**
     * Конструктор исключения.
     *
     * @param errorType тип ошибки
     * @param args      аргументы для форматирования сообщения
     */
    public ProcessedEventException(ErrorType errorType, Object... args) {
        super(errorType, args);
    }
}
