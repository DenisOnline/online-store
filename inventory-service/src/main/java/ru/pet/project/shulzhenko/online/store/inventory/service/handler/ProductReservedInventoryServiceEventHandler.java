package ru.pet.project.shulzhenko.online.store.inventory.service.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.ProductReservedEvent;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.handler.SyncKafkaEventHandler;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;
import ru.pet.project.shulzhenko.online.store.inventory.service.service.ProcessedEventService;
import ru.pet.project.shulzhenko.online.store.inventory.service.service.ProductService;

import java.util.UUID;

/**
 * Обработчик события резервирования товара
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductReservedInventoryServiceEventHandler implements SyncKafkaEventHandler<ProductReservedEvent> {

    private final ProductService inventoryService;
    private final ProcessedEventService processedEventService;

    @Override
    @Transactional
    public void handle(UUID eventId, ProductReservedEvent event) {
        log.info("Получили eventId: {}, обрабатываем event: {}", eventId, event);
        if (!processedEventService.hasCreatedProcessedEvent(eventId)) {
            log.warn("дубликат события event: {}", eventId);
            return;
        }
        log.info("Обработка события eventId: {}", eventId);
        inventoryService.writeOffReservedProductsByIds(event.getOrderItemDtoRequests());
    }

    @Override
    public KafkaEventType getEventType() {
        return KafkaEventType.PRODUCT_RESERVED_EVENT;
    }

    @Override
    public Class<ProductReservedEvent> getPayloadClass() {
        return ProductReservedEvent.class;
    }
}