package ru.pet.project.shulzhenko.online.store.notification.service.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.envelope.KafkaEventEnvelope;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.router.KafkaEventRouter;

/**
 * Слушатель событий из кафки и при получении события создаёт заказ
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReactivePostKafkaListener implements ApplicationRunner {

    private final ReceiverOptions<String, KafkaEventEnvelope> orderReceiverOptions;
    private final KafkaEventRouter router;

    /**
     * Запуск слушателя событий из кафки
     * @param args аргументы
     */
    @Override
    public void run(ApplicationArguments args) {
        KafkaReceiver.create(orderReceiverOptions)
                .receive()
                .flatMap(record ->
                        router.route(record.value())
                                .doOnSuccess(v -> record.receiverOffset().acknowledge())
                                .doOnError(e -> log.error("Kafka processing error", e))
                )
                .subscribe();
    }
}