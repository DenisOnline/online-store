package ru.pet.project.shulzhenko.online.store.order.service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * DTO ответа на запрос о заказе
 */
@Data
@AllArgsConstructor
public class OrderDtoResponse {

    /**
     * UUID заказа
     */
    private UUID orderId;

    /**
     * UUID пользователя, который сделал заказ
     */
    private UUID userId;

    /**
     * Стоимость заказа
     */
    private BigDecimal totalPrice;

    /**
     * Список товаров в заказе
     */
    private List<OrderItemsDtoResponse> items;
}