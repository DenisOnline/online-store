package ru.pet.project.shulzhenko.online.store.order.service.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RetryableTaskType {

    SEND_WRITE_OFF_RESERVED_ITEMS_TO_SERVICE_INVENTORY("СПИСАТЬ ЗАБРОНИРОВАННЫЕ ТОВАРЫ СО СКЛАДА"),
    SEND_COMPENSATION_RESERVED_ITEMS_TO_SERVICE_INVENTORY("КОМПЕНСАЦИЯ ЗАБРОНИРОВАННЫХ ТОВАРОВ"),
    SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION("ОТПРАВОКА СОЗДАНОГО ТОВАРА В СЕРВИС УВЕДОМЛЕНИЙ"),
    SEND_NOTIFICATION_CREATED_ORDER_TO_SERVICE_NOTIFICATION("УВЕДОМЛЕНИЕ О СОЗДАНИИ ТОВАРА"),
    SEND_CREATED_ERROR_ORDER_TO_SERVICE_NOTIFICATION("УВЕДОМЛЕНИЕ ОБ ОТМЕНЕ ЗАКАЗА");

    private String value;

    public static RetryableTaskType fromValue(String value) {
        for (RetryableTaskType status : RetryableTaskType.values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown type: " + value);
    }
}