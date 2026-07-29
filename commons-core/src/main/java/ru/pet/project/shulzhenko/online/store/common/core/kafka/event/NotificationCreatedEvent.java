package ru.pet.project.shulzhenko.online.store.common.core.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaTopicAndGroup;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Событие создания уведомления о создании заказа
 */
@Getter
@Builder
@AllArgsConstructor
public class NotificationCreatedEvent implements KafkaEvent {

    private UUID orderId;

    private Integer quantity;

    private BigDecimal totalPrice;

    private UUID userId;

    @Override
    public KafkaEventType getEventType() {
        return KafkaEventType.NOTIFICATION_ORDER_CREATED_EVENT;
    }

    @Override
    public String getTopic() {
        return KafkaTopicAndGroup.NOTIFICATION_TOPIC;
    }

    @Override
    public UUID getKey() {
        return orderId;
    }
}