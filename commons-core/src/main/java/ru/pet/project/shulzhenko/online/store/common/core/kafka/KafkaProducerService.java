package ru.pet.project.shulzhenko.online.store.common.core.kafka;

import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.KafkaEvent;

/**
 * Сервис для отправки сообщений в Kafka
 */
public interface KafkaProducerService {
    void send(KafkaEvent dto);
}