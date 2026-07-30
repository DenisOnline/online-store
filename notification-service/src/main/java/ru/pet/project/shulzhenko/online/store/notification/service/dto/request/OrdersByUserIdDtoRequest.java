package ru.pet.project.shulzhenko.online.store.notification.service.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.UUID;

/**
 * Dto вывод всех покупок по одному юзеру
 */
@Data
public class OrdersByUserIdDtoRequest {

    /**
     * идентификатор пользователя
     */
    @NotEmpty
    private UUID userId;

}