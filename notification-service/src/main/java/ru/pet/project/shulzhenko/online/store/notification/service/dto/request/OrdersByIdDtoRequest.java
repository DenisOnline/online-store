package ru.pet.project.shulzhenko.online.store.notification.service.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.UUID;

/**
 * Dto на вывод всех покупок по одному заказу
 */
@Data
public class OrdersByIdDtoRequest {

    /**
     * идентификатор заказа
     */
    @NotEmpty
    private UUID orderId;

}