package ru.pet.project.shulzhenko.online.store.api.gateway.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для обновления данных пользователя
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserUpdateEmailRequestDto {

        @NotBlank(message = "Email не может быть пустым")
        @Email(message = "Некорректный формат email")
        @Schema(description = "Email пользователя", example = "user@example.com")
        private String email;
}