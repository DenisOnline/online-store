package ru.pet.project.shulzhenko.online.store.notification.service.handler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.NotificationCreatedEvent;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.handler.ReactiveKafkaEventHandler;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;
import ru.pet.project.shulzhenko.online.store.notification.service.service.NotificationService;
import ru.pet.project.shulzhenko.online.store.notification.service.service.ProcessedEventService;

import java.util.UUID;

/**
 * Обработчик события создания уведомления
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationCreatedNotificationServiceEventHandler implements ReactiveKafkaEventHandler<NotificationCreatedEvent> {

    private final TransactionalOperator transactionalOperator;
    private final ProcessedEventService processedEventService;
    private final NotificationService notificationService;

    @Override
    public Mono<Void> handle(UUID eventId, NotificationCreatedEvent event) {
        return transactionalOperator.transactional(
                processedEventService.tryMarkAsProcessed(eventId)
                        .flatMap(isFirstInsert -> isFirstInsert
                                ? processEvent(eventId, event)
                                : skipDuplicate(eventId))
        );
    }

    private Mono<Void> processEvent(UUID eventId, NotificationCreatedEvent event) {
        log.info("Обрабока NotificationCreatedEvent {}", eventId);
        return notificationService.notify(event)
                .doOnError(ex -> log.error("NotificationCreatedEvent ошибка в процессе обработки, eventId={}", eventId, ex))
                .then();
    }

    private Mono<Void> skipDuplicate(UUID eventId) {
        log.info("Скип дубликата NotificationCreatedEvent, eventId={}", eventId);
        return Mono.empty();
    }

    @Override
    public KafkaEventType getEventType() {
        return KafkaEventType.NOTIFICATION_ORDER_CREATED_EVENT;
    }

    @Override
    public Class<NotificationCreatedEvent> getPayloadClass() {
        return NotificationCreatedEvent.class;
    }
}
