/**
 * @ClassName OrderNotificationDtoRequest
 * @Description TODO (здесь можно кратко описать, что делает класс)
 * @Author ShulzhenkoDS
 * @Version 1.0
 */
package ru.pet.project.shulzhenko.online.store.order.service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
public class OrderNotificationDtoRequest {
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
