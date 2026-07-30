package ru.pet.project.shulzhenko.online.store.order.service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.ColumnTransformer;
import ru.pet.project.shulzhenko.online.store.order.service.utils.RetryableTaskStatusConverter;
import ru.pet.project.shulzhenko.online.store.order.service.utils.RetryableTaskTypeConverter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "retryable_task")
public class RetryableTask {

    @Id
    @GeneratedValue
    private UUID id;

    /**
     * Тело задачи
     */
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String payload;

    @Convert(converter = RetryableTaskTypeConverter.class)
    private RetryableTaskType type;

    /**
     * Тип задачи
     */
    @Convert(converter = RetryableTaskStatusConverter.class)
    private RetryableTaskStatus status;

    /**
     * Время повторного выполнения
     */
    private Instant retryTime;

}