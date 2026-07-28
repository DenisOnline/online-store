package ru.pet.project.shulzhenko.online.store.order.service.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskStatus;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface RetryableTaskRepository extends JpaRepository<RetryableTask, UUID> {

    /**
     * Находит задачи, готовые к повторной обработке.
     *
     * @param type
     * @param retryTime
     * @param status
     * @param pageable
     * @return
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r from RetryableTask r where r.type= :type " +
           "AND r.retryTime<= :retryTime " +
           "AND r.status= :status " +
           "order by r.retryTime asc")
    List<RetryableTask> findRetryableTaskForProcessing(RetryableTaskType type,
                                                       Instant retryTime,
                                                       RetryableTaskStatus status,
                                                       Pageable pageable);
}
