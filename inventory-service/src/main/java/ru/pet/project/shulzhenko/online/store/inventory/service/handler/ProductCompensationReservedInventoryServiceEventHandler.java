package ru.pet.project.shulzhenko.online.store.inventory.service.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.ProductCompensationReservedEvent;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.handler.SyncKafkaEventHandler;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;
import ru.pet.project.shulzhenko.online.store.inventory.service.service.ProcessedEventService;
import ru.pet.project.shulzhenko.online.store.inventory.service.service.ProductService;

import java.util.UUID;

/**
 * Обработчик события отмены зарезервированного товара
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductCompensationReservedInventoryServiceEventHandler implements SyncKafkaEventHandler<ProductCompensationReservedEvent> {

    private final ProductService inventoryService;
    private final ProcessedEventService processedEventService;

    @Override
    @Transactional
    public void handle(UUID eventId, ProductCompensationReservedEvent event) {
        log.info("Получили eventId: {}, обрабатываем event: {}", eventId, event);
        if (!processedEventService.hasCreatedProcessedEvent(eventId)) {
            log.warn("Дубликат события eventId: {}", eventId);
            return;
        }
        log.info("обработка события eventId: {}", eventId);
        inventoryService.compensationReserved(event.getOrderItemDtoRequests());
    }

    @Override
    public KafkaEventType getEventType() {
        return KafkaEventType.PRODUCT_COMPENSATION_RESERVED_EVENT;
    }

    @Override
    public Class<ProductCompensationReservedEvent> getPayloadClass() {
        return ProductCompensationReservedEvent.class;
    }

}