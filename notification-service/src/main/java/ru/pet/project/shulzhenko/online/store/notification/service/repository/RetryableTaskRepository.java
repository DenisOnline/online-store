package ru.pet.project.shulzhenko.online.store.notification.service.repository;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryStatus;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryableTask;

import java.util.UUID;

/**
 * Репозиторий для работы с задачами на повторную отправку
 */
@Repository
public interface  RetryableTaskRepository extends ReactiveCrudRepository<RetryableTask, UUID> {
    /**
     * Поиск задач на повторную отправку по статусу
     * @param status статус задачи
     * @return поток задач
     */
    @Query("""
            SELECT *
            FROM retryable_task
            WHERE status = :status
            """)
    Flux<RetryableTask> findRetryByStatus(RetryStatus status);
}