package ru.pet.project.shulzhenko.online.store.common.core.kafka.event;

import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;

import java.util.UUID;

/**
 * Общий интерфейс для событий
 */
public interface KafkaEvent {
    KafkaEventType getEventType();

    String getTopic();

    UUID getKey();
}