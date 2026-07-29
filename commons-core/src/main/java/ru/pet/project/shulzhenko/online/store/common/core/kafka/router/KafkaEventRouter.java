package ru.pet.project.shulzhenko.online.store.common.core.kafka.router;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.envelope.KafkaEventEnvelope;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.handler.KafkaEventHandler;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.handler.ReactiveKafkaEventHandler;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.handler.SyncKafkaEventHandler;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;

import java.util.Map;
import java.util.UUID;

/**
 * Маршрутизатор Kafka-событий.
 *
 * <p>Выбирает необходимый обработчик на основании типа события
 * {@link KafkaEventType}, преобразует payload из универсального формата
 * в конкретный объект события и передает его в handler.</p>
 *
 * <p>Каждое событие содержит {@code eventId}, который передается обработчику
 * для реализации идемпотентной обработки.</p>
 */
@Log4j2
@Component
@RequiredArgsConstructor
public class KafkaEventRouter {

    private final ObjectMapper objectMapper;
    private final Map<KafkaEventType, KafkaEventHandler<?>> handlers;

    /**
     * Выполняет маршрутизацию Kafka-события.
     *
     * @param envelope универсальная обертка Kafka события
     * @return Mono<Void>
     */
    public Mono<Void> route(KafkaEventEnvelope envelope) {
        KafkaEventHandler<?> handler = handlers.get(envelope.getEventType());
        if (handler == null) {
            return Mono.fromRunnable(() ->
                    log.debug("No handler for event {}", envelope.getEventType())
            );
        }
        Object event = objectMapper.convertValue(
                envelope.getPayload(),
                handler.getPayloadClass()
        );
        return invokeHandler(handler, envelope.getEventId(), event);
    }

    /**
     * Вызывает обработчик события в зависимости от его типа
     * @param rawHandler обработчик события
     * @param eventId идентификатор события
     * @param event объект события
     * @return Mono<Void>
     * @param <T> тип события
     */
    @SuppressWarnings("unchecked")
    private <T> Mono<Void> invokeHandler(KafkaEventHandler<?> rawHandler,
                                         UUID eventId,
                                         Object event) {

        if (rawHandler instanceof SyncKafkaEventHandler<?> syncHandler) {
            return Mono.fromRunnable(() ->
                    ((SyncKafkaEventHandler<T>) syncHandler)
                            .handle(eventId, (T) event)
            );
        }
        if (rawHandler instanceof ReactiveKafkaEventHandler<?> reactiveHandler) {
            return ((ReactiveKafkaEventHandler<T>) reactiveHandler)
                    .handle(eventId, (T) event);
        }
        return Mono.error(new IllegalStateException(
                "Unknown handler type " + rawHandler.getClass()
        ));
    }
}