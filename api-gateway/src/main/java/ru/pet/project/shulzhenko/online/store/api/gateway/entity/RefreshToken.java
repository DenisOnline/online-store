package ru.pet.project.shulzhenko.online.store.api.gateway.entity;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Модель для хранения токенов обновления
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table("refresh_token")
public class RefreshToken {
    /**
     * Идентификатор пользователя
     */
    @Id
    @Column("user_id")
    private UUID userId;
    /**
     * Токен обновления
     */
    @Column("refresh_token")
    private String refreshToken;
    /**
     * Дата истечения действия токена
     */
    @Column("expires_at")
    private Instant expiresAt;
    /**
     * Дата создания токена
     */
    @Column("created_at")
    private Instant createdAt;
}