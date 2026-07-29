package ru.pet.project.shulzhenko.online.store.notification.service.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO вывод всей таблицы заказов
 */
@Data
@Builder
public class OrdersDtoResponse {

    /**
     * Идентификатор
     */
    private UUID id;

    /**
     * Идентификатор заказа
     */
    private UUID orderId;

    /**
     * Идентификатор продукта
     */
    private UUID productId;

    /**
     * Количество продукта
     */
    private Integer quantity;

    /**
     * Стоимость продукта
     */
    private BigDecimal price;

    /**
     * Скидка на продукт
     */
    private BigDecimal sale;

    /**
     * Сумма к оплате с учетом скидки
     */
    private BigDecimal totalPrice;

    /**
     * Идентификатор пользователя
     */
    private UUID userId;

    /**
     * Дата создания заказа
     */
    private LocalDateTime createdAt;

}