package ru.pet.project.shulzhenko.online.store.common.core.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemsDto {

    /**
     * id продукта
     */
    @NotEmpty
    private UUID productId;

    /**
     * Количество товара в заказе
     */
    @NotEmpty
    private Integer quantity;

}