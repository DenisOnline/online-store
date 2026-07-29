package ru.pet.project.shulzhenko.online.store.notification.service.service;

import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.KafkaEvent;

/**
 * Интерфейс сервиса уведомлений
 */
public interface NotificationService {

    /**
     * Метод отправки уведомления
     * @param event событие, о котором необходимо уведомить
     */
    Mono<Void> notify(KafkaEvent event);

}