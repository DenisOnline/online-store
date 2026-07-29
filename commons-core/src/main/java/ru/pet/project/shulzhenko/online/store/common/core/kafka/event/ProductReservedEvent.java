package ru.pet.project.shulzhenko.online.store.common.core.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import ru.pet.project.shulzhenko.online.store.common.core.dto.request.OrderItemsDto;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaTopicAndGroup;

import java.util.List;
import java.util.UUID;

/**
 * Событие о списании зарезервированных товаров
 */
@Getter
@Builder
@AllArgsConstructor
public class ProductReservedEvent implements KafkaEvent {

    private UUID orderId;

    private List<OrderItemsDto> orderItemDtoRequests;

    @Override
    public KafkaEventType getEventType() {
        return KafkaEventType.PRODUCT_RESERVED_EVENT;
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