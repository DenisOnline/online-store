package ru.pet.project.shulzhenko.online.store.common.core.util;

import lombok.Getter;

/**
 * Перечисление шаблонов лог-сообщений приложения.
 */
@Getter
public enum LogType {

    DEBUG_API_REQUEST("Запрос к API {}"),
    DEBUG_API_RESPONSE("Запрос к API {} успешный"),

    //api gateway
    USER_SEARCH_BY_UUID("Поиск пользователя по uuid. uuid={}"),
    USER_SEARCH_BY_EMAIL("Поиск пользователя по email. email={}"),
    UPDATE_USER_BY_UUID("Обновление пользователя по uuid. uuid={}"),
    UPDATE_USER_BY_UUID_SUCCESS("Обновление пользователя по uuid успешно. uuid={}, новый email={}"),
    AUTH_LOGIN_ATTEMPT("Попытка входа в систему. username={}"),
    AUTH_LOGIN_SUCCESS("Вход в систему прошел успешно. userId={}, username={}"),
    AUTH_REGISTER_ATTEMPT("Попытка регистрации. username={}"),
    AUTH_TOKEN_REFRESH("Обновление JWT токена"),
    AUTH_TOKEN_GENERATE("Генерация JWT токена"),
    USER_CREATE_START("Создание пользователя. username={}"),
    USER_CREATED("Пользователь успешно создан. userId={}, username={}"),
    AUTH_PROFILE_FETCH("Получение текущего профиля пользователя. username={}"),
    USER_FETCH_ALL_START("Получение всех пользователей..."),
    USER_FETCH_ALL_RESULT("Получение всех пользователей. totalElements={}"),
    USER_DELETE_START("Удаление пользователя. userId={}"),
    USER_DELETED("Пользователь успешно удален. userId={}"),
    AUTHENTICATED_USER("Аунтифицированный пользователь: {}"),

    //inventory service
    GETTING_LIST_PRODUCTS_BY_GRPC("Получение списка продуктов по grpc"),
    GETTING_PRODUCTS_FROM_REPOSITORY("Получение списка продуктов из репозитория"),
    GETTING_ALL_PRODUCTS("Получение списка всех продуктов из репозитория"),
    GETTING_PRODUCT_BY_UUID("Получение продукта по uuid={}"),
    CREATING_PRODUCT("Создание продукта. Имя продукта={}"),
    DELETING_PRODUCT_BY_UUID("Удаление продукта по uuid={}"),
    SENDING_RESPONSE_GRPC("Отправка списка продуктов по grpc"),
    NOT_ENOUGH_PRODUCT("Товар по UUID: {} имеет недостаточное количество на складе. Требуется: {}, остатки на складе: {}"),
    RESERVATION_FAILED("Ошибка резервирования товара. Ошибка: {}."),

    //order service
    ERROR_CREATING_ORDER("Ошибка при создании заказа. Не хватает товара \"{}\" на складе. Товара на складе: {}, товара в запросе: {}"),
    CHECKING_AVAILABILITY_PRODUCT_IN_INVENTORY_SERVICE("Проверка наличия товаров на складе"),
    SENDING_EVENTS_TO_KAFKA("Отправка информации о заказе в Kafka"),
    EVENTS_SEND_TO_KAFKA("Отправлено событие в кафка"),
    GENERATING_REQUEST_TO_INVENTORY_SERVICE("Формирование запроса в Inventory service по grpc"),
    SENDING_REQUEST_TO_INVENTORY_SERVICE("Отправка запроса в Inventory service по grpc"),
    GETTING_RESPONSE_FROM_INVENTORY_SERVICE("Получен ответ от inventory-service: {} продуктов"),
    CREATING_ORDER("Создание заказа для пользователя: {}"),
    CREATING_ORDER_SUCCESS("Заказ успешно создан: idOrder={}"),
    CALCULATING_ORDER_COST("Расчет стоимости заказа для пользователя idUser={}"),
    ORDER_STATUS_UPDATE_START("Обновление статуса заказа. orderId={}, newStatus={}"),
    ORDER_STATUS_UPDATED("Статус заказа обновлен. orderId={}"),

    //notification service
    ALL_ORDERS_BY_ORDER_ID("Вывод всех покупок по одному заказу по orderId: {}"),
    ALL_ORDERS_BY_USER_ID("Вывод всех покупок по одному юзеру userId: {}"),
    ALL_ORDERS("Вывод всей таблицы заказов"),
    CREATE_ORDERS("Создание заказа по orderId = {}, полученного из кафка "),
    CREATE_ORDER_SUCCESSFULLY("Создание заказа по имени orderId = {}, полученного из кафка "),
    CREATE_ORDER_ERROR("Ошибка при создании заказа с  orderId = {}, ошибка: {}"),
    CREATE_REQUEST_TO_USER_GRPC_SERVICE("Формирование запроса в UserGrpcService для получения email пользователя по userId: {}"),
    GRPC_REQUEST_GET_USER_EMAIL_BY_USER_ID("Запрос по grpc для получения email пользователя по userId: {}"),
    GRPC_RESPONSE_GET_USER_EMAIL_BY_USER_ID("Получен email: {} пользователя по grpc по userId: {}"),
    GRPC_RESPONSE_GET_USER_EMAIL_BY_USER_ID_ERROR("Ошибка при получении email пользователя по userId: {} - ошибка: {}"),
    GRPC_RESPONSE_GET_USER_EMAIL_BY_USER_ID_ERROR_STATUS("Ошибка при получении email пользователя. gRPC статус: {} - {}"),
    KAFKA_GET_POST_CREATE_EVENT("Получено сообщение из кафка: {}. По топику; {}"),
    KAFKA_GET_POST_CREATE_EVENT_ERROR("Ошибка при получении сообщения из кафка"),

    //GlobalExceptionHandler
    UNAUTHORIZED_ACCESS_URI("Несанкционированный доступ. uri={}"),
    FAILED_TO_SERIALIZE_ERROR_RESPONSE("Не удалось сериализовать ответ на ошибку. error={}"),
    ACCESS_DENIED("Доступ запрещён. user={}, uri={}"),
    SERVICE_EXCEPTION("ServiceException [{}] [{}]: {}"),
    UNEXPECTED_EXCEPTION("Unexpected exception: {}"),
    VALIDATION_FAILED("Validation failed: {}"),
    INVALID_REQUEST_BODY("Invalid request body: {}");

    /**
     * Шаблон лог-сообщения.
     */
    private final String message;

    LogType(String message) {
        this.message = message;
    }

}