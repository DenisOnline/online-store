package ru.pet.project.shulzhenko.online.store.notification.service.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.OrderCreatedEvent;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.handler.ReactiveKafkaEventHandler;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;
import ru.pet.project.shulzhenko.online.store.notification.service.service.OrderService;
import ru.pet.project.shulzhenko.online.store.notification.service.service.ProcessedEventService;

import java.util.UUID;

/**
 * Обработчик события OrderCreatedEvent
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedEventNotificationServiceHandler implements ReactiveKafkaEventHandler<OrderCreatedEvent> {

    private final ProcessedEventService processedEventService;
    private final OrderService orderService;

    @Override
    public Mono<Void> handle(UUID eventId, OrderCreatedEvent event) {
        return processedEventService.tryMarkAsProcessed(eventId)
                .flatMap(isFirstInsert -> {
                            if (!isFirstInsert) {
                                log.warn("Дубль eventId: {}", eventId);
                                return Mono.empty();
                            }
                    log.info("Обработка события OrderCreatedEvent {}", eventId);
                            return orderService.createOrder(event).then();
                        }
                );
    }

    @Override
    public KafkaEventType getEventType() {
        return KafkaEventType.ORDER_CREATED_EVENT;
    }

    @Override
    public Class<OrderCreatedEvent> getPayloadClass() {
        return OrderCreatedEvent.class;
    }
}