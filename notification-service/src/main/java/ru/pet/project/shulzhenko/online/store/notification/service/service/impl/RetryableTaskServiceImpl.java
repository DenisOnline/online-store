package ru.pet.project.shulzhenko.online.store.notification.service.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.exception.NotificationException;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryStatus;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryTaskType;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.notification.service.repository.RetryableTaskRepository;
import ru.pet.project.shulzhenko.online.store.notification.service.service.RetryableTaskService;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetryableTaskServiceImpl implements RetryableTaskService {

    @Value("${retryable-task.max-retry-count}")
    private static int MAX_RETRY_COUNT;

    private final ObjectMapper objectMapper;
    private final RetryableTaskRepository retryableTaskRepository;

    /**
     * Сохранение задачи в БД
     * <ul>
     *     <li>Сериализация в JSON</li>
     *     <li>Создание модели RetryableTask</li>
     *     <li>Сохранение модели</li>
     *     <li>Логирование успеха</li>
     * </ul>
     *
     * @param type
     * @param payload
     * @param throwable
     * @return
     */
    @Override
    public Mono<Void> save(
            RetryTaskType type,
            Object payload,
            Throwable throwable
    ) {
        return Mono.fromCallable(() -> {
                    String payloadFromJson = objectMapper.writeValueAsString(payload);
                    return RetryableTask.builder()
                            .id(UUID.randomUUID())
                            .type(RetryTaskType.EMAIL)
                            .status(RetryStatus.PENDING)
                            .payload(payloadFromJson)
                            .retryCount(0)
                            .maxRetryCount(MAX_RETRY_COUNT)
                            .lastError(getErrorMessage(throwable))
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();
                })
                .flatMap(retryableTaskRepository::save)
                .doOnSuccess(task ->
                        log.warn(
                                "Создана retry-задача id={}, type={}",
                                task.getId(),
                                task.getType()
                        )
                )
                .then();
    }

    /**
     * Поиск задач по статусу
     *
     * @param status
     * @return
     */
    @Override
    public Flux<RetryableTask> findRetryByStatus(RetryStatus status) {
        return retryableTaskRepository.findRetryByStatus(status);
    }

    /**
     * Обновление статуса задачи на SUCCESS
     *
     * @param id
     * @return
     */
    public Mono<Void> remarkStatus(UUID id, RetryStatus status) {
        return retryableTaskRepository.findById(id)
                .switchIfEmpty(
                        Mono.error(
                                new NotificationException("Retry task по ID: {} не найдена: " + id)
                        )
                )
                .flatMap(task -> {
                    task.setStatus(status);
                    task.setUpdatedAt(LocalDateTime.now());
                    return retryableTaskRepository.save(task);
                })
                .then();
    }

    /**
     * Увеличение счетчика попыток и обновление статуса, если достигнут лимит попыток, то обновляется на статус FAILED
     *
     * @param id
     * @param throwable
     * @return
     */
    @Override
    public Mono<Void> incrementRetry(UUID id, Throwable throwable) {
        return retryableTaskRepository.findById(id)
                .switchIfEmpty(
                        Mono.error(
                                new NotificationException("Retry task по ID: {} не найдена: " + id)
                        )
                )
                .flatMap(task -> {
                    int retryCount = task.getRetryCount() + 1;
                    task.setLastError(getErrorMessage(throwable));
                    task.setUpdatedAt(LocalDateTime.now());
                    if (retryCount > task.getMaxRetryCount()) {
                        task.setStatus(RetryStatus.FAILED);
                        return retryableTaskRepository.save(task);
                    }
                    task.setRetryCount(retryCount);
                    return retryableTaskRepository.save(task);
                }).then();
    }

    /**
     * Получение сообщения об ошибке
     *
     * @param throwable ошибка
     * @return сообщение
     */
    private String getErrorMessage(Throwable throwable) {
        if (throwable == null) {
            return null;
        }
        return throwable.getClass().getSimpleName();
    }
}
