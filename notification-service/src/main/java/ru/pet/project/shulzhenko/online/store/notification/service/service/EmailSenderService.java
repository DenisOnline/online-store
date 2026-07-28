package ru.pet.project.shulzhenko.online.store.notification.service.service;

import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.notification.service.template.EmailMessage;

public interface EmailSenderService {
    Mono<Void> send(EmailMessage message);
}