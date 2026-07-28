package ru.pet.project.shulzhenko.online.store.order.service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import ru.pet.project.shulzhenko.online.store.common.core.entity.Priceable;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Класс DTO для передачи данных о продукте в заказе
 */
@Data
@AllArgsConstructor
public class OrderItemsDtoResponse implements Priceable {

    /**
     * UUID продукта
     */
    private UUID productId;

    /**
     * Название продукта
     */
    private String name;

    /**
     * Количество продукта
     */
    private Integer quantity;

    /**
     * Цена продукта
     */
    private BigDecimal price;

    /**
     * Скидка на продукт
     */
    private BigDecimal sale;
}