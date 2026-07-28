package ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO для передачи refresh-токена.
 *
 * <p>Используется для обновления access-токена при действительном refresh-токене.</p>
 *
 * <p>Поля:</p>
 * <ul>
 *     <li>refreshToken — токен обновления (обязательное поле)</li>
 * </ul>
 */
public record RefreshTokenDto(

        @NotBlank
        @Schema(
                description = "JWT-токен обновления",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
        )
        String refreshToken

) {
}