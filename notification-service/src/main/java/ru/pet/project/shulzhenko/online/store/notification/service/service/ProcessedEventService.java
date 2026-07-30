package ru.pet.project.shulzhenko.online.store.notification.service.service;

import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProcessedEventService {

    Mono<Boolean> tryMarkAsProcessed(UUID eventId);

}