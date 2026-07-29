package ru.pet.project.shulzhenko.online.store.api.gateway.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO для передачи учетных данных пользователя.
 *
 * <p>Используется при регистрации и аутентификации пользователя.</p>
 */
public record UserCredentialsRequestDto(

        @NotBlank
        @Size(max = 50)
        @Schema(
                description = "Имя пользователя",
                example = "PupkinZalupkin2010"
        )
        String username,

        @NotBlank
        @Size(min = 3, max = 64)
        @Schema(
                description = "Пароль пользователя",
                example = "12345"
        )
        String password

) {
}