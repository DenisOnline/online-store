package ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

/**
 * DTO для передачи JWT-токенов (access и refresh).
 *
 * <p>Используется как ответ при успешной аутентификации или обновлении токена.</p>
 */
@Builder
public record JwtAuthenticationDto(

        @NotBlank
        @Schema(
                description = "JWT-токен доступа",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        )
        String accessToken,

        @NotBlank
        @Schema(
                description = "JWT-токен обновления",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        )
        String refreshToken

) {
}