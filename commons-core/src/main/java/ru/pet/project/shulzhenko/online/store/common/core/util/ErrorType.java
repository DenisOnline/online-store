package ru.pet.project.shulzhenko.online.store.common.core.util;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Перечисление типов ошибок приложения.
 * Применяется в кастомных исключениях и глобальном обработчике ошибок, содержит HTTP-статусы для REST-ответов.
 */
@Getter
public enum ErrorType {

    //api gateway
    NO_SUCH_USER_BY_USERNAME("Пользователь с username: {%s} не найден", HttpStatus.NOT_FOUND),
    NO_SUCH_USER_BY_UUID("Пользователь с UUID: {%s} не найден", HttpStatus.NOT_FOUND),
    USERNAME_ALREADY_EXISTS("Email: {%s} уже существует", HttpStatus.CONFLICT),
    INVALID_REFRESH_TOKEN("Недопустимый токен обновления", HttpStatus.UNAUTHORIZED),
    USERNAME_OR_PASSWORD_IS_NOT_CORRECT("USERNAME_OR_PASSWORD_IS_NOT_CORRECT", HttpStatus.UNAUTHORIZED),
    UNEXPECTED_TOKEN_TYPE("Неожиданный тип токена", HttpStatus.BAD_REQUEST),
    JWT_VALIDATION_FAILED("JWT_VALIDATION_FAILED", HttpStatus.UNAUTHORIZED),
    NOT_FOUND_USERNAME("Пользователь с username: {%s} не найден", HttpStatus.NOT_FOUND),
    FAILED_GET_USER_BY_USERNAME("Не удалось получить пользователя с помощью username: {%s}", HttpStatus.INTERNAL_SERVER_ERROR),
    JWT_HAS_ALREADY_BEEN_UPDATED("JWT уже был обновлен в базе для пользователя username: {%s}", HttpStatus.BAD_REQUEST),

    //inventory service,
    NO_SUCH_PRODUCT_BY_UUID("Продукт с UUID: {%s} не найден", HttpStatus.NOT_FOUND),
    NO_SUCH_PRODUCTS_BY_UUIDS("Продукты по UUIDS не найдены", HttpStatus.NOT_FOUND),
    NOT_ENOUGH_PRODUCT("Товар по UUID: {} имеет недостаточное количество на складе. Требуется: {}, остатки на складе: {}", HttpStatus.BAD_REQUEST),
    RESERVATION_FAILED("Ошибка резервирования товара. Ошибка: {}.", HttpStatus.BAD_REQUEST),

    //GlobalExceptionHandler,
    INVALID_REQUEST("INVALID_REQUEST", HttpStatus.BAD_REQUEST),
    INTERNAL_SERVER_ERROR("INTERNAL_SERVER_ERROR", HttpStatus.INTERNAL_SERVER_ERROR),
    VALIDATION_FAILED("VALIDATION_FAILED", HttpStatus.BAD_REQUEST),
    NO_PERMISSION("У пользователя нет прав на выполнение этого действия", HttpStatus.FORBIDDEN),
    NO_PERMISSION_ADMIN_OR_OWNER("Пользователь не является администратором или владельцем ресурса", HttpStatus.FORBIDDEN),
    INVALID_VALUE_S_ACCEPTED_VALUES_S("Неверное значение параметра '%s'. Допустимое значение: [%s]", HttpStatus.BAD_REQUEST),

    //order service
    LIST_UUID_IS_EMPTY("Список UUID пуст", HttpStatus.BAD_REQUEST),
    ERROR_CREATING_ORDER("Ошибка при создании заказа. Не хватает товара на складе.", HttpStatus.BAD_REQUEST),
    NO_SUCH_ORDER_BY_UUID("Нет заказа с UUID: {%s}", HttpStatus.NOT_FOUND),
    NO_SUCH_ORDERS_BY_USER_UUID("Нет заказа по userId: {%s}", HttpStatus.NOT_FOUND),

    //notification service
    ORDER_BY_UUID_NOT_FOUND("Заказ по orderId: {%s} не найден", HttpStatus.NOT_FOUND),
    ORDER_BY_USER_UUID_NOT_FOUND("Заказ по userId: {%s} не найден", HttpStatus.NOT_FOUND),
    ORDERS_NOT_FOUND("Заказы не найдены", HttpStatus.NOT_FOUND);

    /**
     * Текст сообщения об ошибке.
     */
    private final String message;
    /**
     * HTTP-статус, возвращаемый клиенту.
     */
    private final HttpStatus status;

    ErrorType(String message, HttpStatus status) {
        this.message = message;
        this.status = status;
    }
}