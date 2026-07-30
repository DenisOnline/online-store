package ru.pet.project.shulzhenko.online.store.inventory.service.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class ProductDtoResponse {

    /**
     * Идентификатор продукта
     */
    private UUID id;

    /**
     * Имя продукта
     */
    private String name;

    /**
     * Количество продукта
     */
    private int quantity;

    /**
     * Цена продукта
     */
    private BigDecimal price;

    /**
     * Скидка продукта
     */
    private BigDecimal sale;
}