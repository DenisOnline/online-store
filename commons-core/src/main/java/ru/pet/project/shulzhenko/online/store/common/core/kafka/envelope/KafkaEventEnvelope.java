package ru.pet.project.shulzhenko.online.store.common.core.kafka.envelope;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;

import java.util.UUID;

/**
 * Обертка для всех событий, отправляемых в Kafka
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class KafkaEventEnvelope {

    /**
     * id для идемпотентной обработки события на стороне consumer'а.
     */
    private UUID eventId;

    /**
     * тип события.
     */
    private KafkaEventType eventType;

    /**
     * тело события.
     */
    private JsonNode payload;
}