package ru.pet.project.shulzhenko.online.store.common.core.kafka.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.KafkaProducerService;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.envelope.KafkaEventEnvelope;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.KafkaEvent;

import java.util.UUID;

/**
 * Сервис для отправки сообщений в кафку
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerServiceImpl implements KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void send(KafkaEvent event) {
        KafkaEventEnvelope envelope = new KafkaEventEnvelope(
                UUID.randomUUID(),
                event.getEventType(),
                objectMapper.valueToTree(event)
        );
        kafkaTemplate.send(event.getTopic(), String.valueOf(event.getKey()), envelope)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Сообщение не отправилось в кафку, ошибка: {}", ex);
                        } else {
                            log.info("Сообщение успешно отправилось в кафку: {}", result.getRecordMetadata());
                        }
                    });
    }
}