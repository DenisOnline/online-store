package ru.pet.project.shulzhenko.online.store.api.gateway.repository;

import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.RefreshToken;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends ReactiveCrudRepository<RefreshToken, UUID> {
    /**
     * Вставляет или обновляет refresh-токен пользователя.
     * Обходит стандартный save(), так как @Id (user_id) — внешний ключ,
     * а не автогенерируемое значение, из-за чего Spring Data R2DBC
     * неверно определяет insert/update по правилу "id == null".
     */
    @Modifying
    @Query("""
            INSERT INTO refresh_token (user_id, refresh_token, expires_at, created_at)
            VALUES (:userId, :refreshToken, :expiresAt, :createdAt)
            ON CONFLICT (user_id)
            DO UPDATE SET refresh_token = EXCLUDED.refresh_token,
                          expires_at = EXCLUDED.expires_at,
                          created_at = EXCLUDED.created_at
            """)
    Mono<Integer> upsert(UUID userId, String refreshToken, Instant expiresAt, Instant createdAt);

    /**
     * Удаляет refresh-токен пользователя по его ID.
     * @param userId ID пользователя
     * @return true, если токен был удалён, иначе false
     */
    Mono<Boolean> deleteByUserId(UUID userId);
}