package ru.pet.project.shulzhenko.online.store.common.core.exception;

import lombok.Getter;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

/**
 * Базовое сервисное исключение для всех ошибок бизнес-логики.
 *
 * <p>Содержит {@link ErrorType} и аргументы для форматирования сообщения.</p>
 */
@Getter
public class BaseException extends RuntimeException {

    private final ErrorType errorType;
    private final Object[] args;

    /**
     * Конструктор исключения.
     *
     * @param errorType тип ошибки
     * @param args аргументы для форматирования сообщения
     */
    public BaseException(ErrorType errorType, Object... args) {
        super(String.format(errorType.getMessage(), args));
        this.errorType = errorType;
        this.args = args;
    }
}