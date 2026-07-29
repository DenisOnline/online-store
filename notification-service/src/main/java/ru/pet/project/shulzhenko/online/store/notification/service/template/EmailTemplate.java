package ru.pet.project.shulzhenko.online.store.notification.service.template;

import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.KafkaEvent;

public interface EmailTemplate<T extends KafkaEvent> {

    Class<T> getEventClass();

    Mono<EmailMessage> buildMessage(T event);
}