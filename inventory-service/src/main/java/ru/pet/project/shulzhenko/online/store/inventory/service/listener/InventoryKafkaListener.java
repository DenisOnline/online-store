package ru.pet.project.shulzhenko.online.store.inventory.service.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.envelope.KafkaEventEnvelope;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.router.KafkaEventRouter;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaTopicAndGroup;

/**
 * Слушатель событий из Kafka
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryKafkaListener {

    private final KafkaEventRouter router;

    @KafkaListener(
            topics = KafkaTopicAndGroup.INVENTORY_TOPIC,
            groupId = KafkaTopicAndGroup.INVENTORY_GROUP
    )
    public void listen(KafkaEventEnvelope envelope) {
        log.info("Inventory-service получение события из Kafka");
        router.route(envelope)
                .doOnError(e -> log.error("Kafka error ", e))
                .block();
    }
}
