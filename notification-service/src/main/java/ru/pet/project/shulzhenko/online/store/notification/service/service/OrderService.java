package ru.pet.project.shulzhenko.online.store.notification.service.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.OrderCreatedEvent;
import ru.pet.project.shulzhenko.online.store.notification.service.dto.response.OrdersDtoResponse;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.Order;

import java.util.UUID;

/**
 * Сервис для работы с заказами
 */
public interface OrderService {

    /**
     * Метод для получения всех заказов
     * @return поток заказов
     */
    Flux<OrdersDtoResponse> getAllOrders();

    /**
     * Метод для получения заказов по id
     * @param orderId id заказа
     * @return поток заказов
     */
    Flux<OrdersDtoResponse> getOrdersByOrderId(UUID orderId);

    /**
     * Метод для получения заказов по id пользователя
     * @param userId id пользователя
     * @return поток заказов
     */
    Flux<OrdersDtoResponse> getOrdersByUserId(UUID userId);

    /**
     * Метод для создания заказа
     * @param orderCreatedEvent данные о заказе
     * @return поток заказов
     */
    Mono<Order> createOrder(OrderCreatedEvent orderCreatedEvent);
}