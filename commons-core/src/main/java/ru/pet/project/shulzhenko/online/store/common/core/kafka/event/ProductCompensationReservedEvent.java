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
 * Собитие для компенсации резервирования товара
 */
@Getter
@Builder
@AllArgsConstructor
public class ProductCompensationReservedEvent implements KafkaEvent {

    private List<OrderItemsDto> orderItemDtoRequests;

    @Override
    public KafkaEventType getEventType() {
        return KafkaEventType.PRODUCT_COMPENSATION_RESERVED_EVENT;
    }

    public String getTopic() {
        return KafkaTopicAndGroup.INVENTORY_TOPIC;
    }

    @Override
    public UUID getKey() {
        return UUID.randomUUID();
    }

}