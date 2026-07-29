package ru.pet.project.shulzhenko.online.store.notification.service.controller;

import org.springframework.web.bind.annotation.PathVariable;
import reactor.core.publisher.Flux;
import ru.pet.project.shulzhenko.online.store.notification.service.dto.response.OrdersDtoResponse;

import java.util.UUID;

public interface OrdersApi {

    /**
     * Вывод всей таблицы заказов
     *
     * @return Flux<OrdersDtoResponse> - список всех заказов
     */
    Flux<OrdersDtoResponse> getAllOrders();

    /**
     * Вывод всех покупок по одному заказу
     * @param orderId id заказа
     * @return Flux<OrdersDtoResponse> - список всех покупок по одному заказу
     */
    Flux<OrdersDtoResponse> getAllOrdersByOrderId(@PathVariable UUID orderId);

    /**
     * Вывод всех покупок по одному юзеру
     * @param userId id юзера
     * @return Flux<OrdersDtoResponse> - список всех покупок по одному юзеру
     */
    Flux<OrdersDtoResponse> getAllOrdersUserById(@PathVariable UUID userId);

}