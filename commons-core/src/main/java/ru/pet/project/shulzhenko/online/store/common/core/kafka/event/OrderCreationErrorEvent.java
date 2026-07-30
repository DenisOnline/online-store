package ru.pet.project.shulzhenko.online.store.common.core.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaTopicAndGroup;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * События для уведомления об ошибке создания заказа
 */
@Getter
@Builder
@AllArgsConstructor
public class OrderCreationErrorEvent implements KafkaEvent {

    private UUID userId;

    private BigDecimal totalPrice;

    @Override
    public KafkaEventType getEventType() {
        return KafkaEventType.NOTIFICATION_ORDER_ERROR_CREATED_EVENT;
    }

    @Override
    public String getTopic() {
        return KafkaTopicAndGroup.NOTIFICATION_TOPIC;
    }

    @Override
    public UUID getKey() {
        return UUID.randomUUID();
    }
}