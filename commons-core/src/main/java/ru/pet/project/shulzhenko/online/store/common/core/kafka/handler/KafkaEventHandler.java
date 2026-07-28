package ru.pet.project.shulzhenko.online.store.common.core.kafka.handler;

import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;

/**
 * Общий интерфейс для обработчиков событий
 *
 * @param <T> тип события
 */
public interface KafkaEventHandler<T> {

    KafkaEventType getEventType();

    Class<T> getPayloadClass();
}