package ru.pet.project.shulzhenko.online.store.notification.service.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryStatus;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryTaskType;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryableTask;

import java.util.UUID;

public interface RetryableTaskService {

    Mono<Void> save(
            RetryTaskType type,
            Object payload,
            Throwable throwable
    );

    Flux<RetryableTask> findRetryByStatus(RetryStatus status);

    Mono<Void> remarkStatus(UUID id, RetryStatus status);

    Mono<Void> incrementRetry(UUID id, Throwable throwable);
}