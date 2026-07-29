package ru.pet.project.shulzhenko.online.store.common.core.kafka.handler;

import java.util.UUID;

/**
 * Обработчик события в синхронном режиме
 * @param <T>
 */
public interface SyncKafkaEventHandler<T> extends KafkaEventHandler<T> {

    void handle(UUID eventId, T event);

}