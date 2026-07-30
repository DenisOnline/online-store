package ru.pet.project.shulzhenko.online.store.common.core.kafka.handler;

import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Обработчик событий, работающий в реактивном стиле
 * @param <T> тип события
 */
public interface ReactiveKafkaEventHandler<T> extends KafkaEventHandler<T> {

    Mono<Void> handle(UUID eventId, T event);

}