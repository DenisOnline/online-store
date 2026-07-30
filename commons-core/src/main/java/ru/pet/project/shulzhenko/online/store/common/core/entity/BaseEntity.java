package ru.pet.project.shulzhenko.online.store.common.core.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

/**
 * БАзовая сущность
 */
@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    /**
     * Идентификатор сущности
     */
    @Id
    @GeneratedValue
    private UUID id;

    /**
     *  Дата создания
     */
    @CreatedDate
    @Column(name = "created_at")
    private Instant createdAt;

    /**
     *  Дата обновления
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    /**
     *  Версия для оптимистической блокировки
     */
    @Version
    @Column(nullable = false)
    private Long version = 0L;

}