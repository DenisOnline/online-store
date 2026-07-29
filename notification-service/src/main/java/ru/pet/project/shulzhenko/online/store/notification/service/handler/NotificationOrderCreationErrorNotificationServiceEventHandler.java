package ru.pet.project.shulzhenko.online.store.notification.service.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.OrderCreationErrorEvent;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.handler.ReactiveKafkaEventHandler;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;
import ru.pet.project.shulzhenko.online.store.notification.service.service.NotificationService;
import ru.pet.project.shulzhenko.online.store.notification.service.service.ProcessedEventService;

import java.util.UUID;

/**
 * Обработчик события OrderCreationErrorEvent
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationOrderCreationErrorNotificationServiceEventHandler implements ReactiveKafkaEventHandler<OrderCreationErrorEvent> {

    private final TransactionalOperator transactionalOperator;
    private final ProcessedEventService processedEventService;
    private final NotificationService notificationService;

    @Override
    public Mono<Void> handle(UUID eventId, OrderCreationErrorEvent event) {
        return transactionalOperator.transactional(
                processedEventService.tryMarkAsProcessed(eventId)
                        .flatMap(isFirstInsert -> {
                            if (!isFirstInsert) {
                                log.warn("Дубль события eventId: {}", eventId);
                                return Mono.empty();
                            }
                            log.info("Обработка события OrderCreationErrorEvent {}", eventId);
                            return notificationService.notify(event).then();
                        })
        );
    }

    @Override
    public KafkaEventType getEventType() {
        return KafkaEventType.NOTIFICATION_ORDER_ERROR_CREATED_EVENT;
    }

    @Override
    public Class<OrderCreationErrorEvent> getPayloadClass() {
        return OrderCreationErrorEvent.class;
    }
}