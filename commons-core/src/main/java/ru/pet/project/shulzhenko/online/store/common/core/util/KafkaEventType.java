package ru.pet.project.shulzhenko.online.store.common.core.util;

import lombok.Getter;

/**
 * Типы событий в Kafka
 */
@Getter
public enum KafkaEventType {
    PRODUCT_RESERVED_EVENT,
    PRODUCT_COMPENSATION_RESERVED_EVENT,
    NOTIFICATION_ORDER_CREATED_EVENT,
    NOTIFICATION_ORDER_ERROR_CREATED_EVENT,
    ORDER_CREATED_EVENT
}