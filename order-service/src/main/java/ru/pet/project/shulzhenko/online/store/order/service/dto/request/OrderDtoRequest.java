package ru.pet.project.shulzhenko.online.store.order.service.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO для создания заказа
 */
@Data
@Builder
public class OrderDtoRequest {

    /**
     * Описание заказа
     */
    @NotBlank
    @Size(min = 5, max = 500)
    @Schema(description = "Описание заказа", example = "Заказ Пупкина Залупкина. Продукты из Пятерочки")
    private String description;

    /**
     * Список продуктов
     */
    @NotEmpty
    @Size(min = 1)
    private List<OrderItemDtoRequest> orderItemDtoRequests;
}