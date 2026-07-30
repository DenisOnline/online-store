package ru.pet.project.shulzhenko.online.store.order.service.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

/**
 * Dto запрос на добавление товара в заказ
 */
@Data
public class OrderItemDtoRequest {

    /**
     * id продукта
     */
    @NotNull
    private UUID productId;

    /**
     * Количество товара в заказе
     */
    @NotNull
    private Integer quantity;

}