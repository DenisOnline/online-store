package ru.pet.project.shulzhenko.online.store.notification.service.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("retryable_task")
public class RetryableTask {

    @Id
    private UUID id;

    /**
     * Тип задачи
     */
    @Column("type")
    private RetryTaskType type;

    /**
     * Статус
     */
    @Column("status")
    private RetryStatus status;

    /**
     * JSON с EmailMessage
     */
    @Column("payload")
    private String payload;

    /**
     * Количество попыток
     */
    @Column("retry_count")
    private Integer retryCount;

    /**
     * Максимальное количество попыток
     */
    @Column("max_retry_count")
    private Integer maxRetryCount;

    /**
     * Последняя ошибка
     */
    @Column("last_error")
    private String lastError;

    /**
     * Дата создания задачи
     */
    @Column("created_at")
    private LocalDateTime createdAt;

    /**
     * Дата обновления задачи
     */
    @Column("updated_at")
    private LocalDateTime updatedAt;
}
