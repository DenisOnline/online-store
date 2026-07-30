package ru.pet.project.shulzhenko.online.store.common.core.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaTopicAndGroup;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Собитие создания заказа для отправки в инвентори сервис
 */
@Getter
@Builder
@AllArgsConstructor
public class OrderCreatedEvent implements KafkaEvent {

    private UUID orderId;

    private UUID productId;

    private Integer quantity;

    private BigDecimal price;

    private BigDecimal sale;

    private BigDecimal totalPrice;

    private UUID userId;

    private LocalDateTime createdAt;

    @Override
    public KafkaEventType getEventType() {
        return KafkaEventType.ORDER_CREATED_EVENT;
    }

    @Override
    public String getTopic() {
        return KafkaTopicAndGroup.INVENTORY_TOPIC;
    }

    @Override
    public UUID getKey() {
        return orderId;
    }
}