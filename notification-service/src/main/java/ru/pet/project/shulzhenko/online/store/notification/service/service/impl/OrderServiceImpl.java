package ru.pet.project.shulzhenko.online.store.notification.service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.OrderCreatedEvent;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;
import ru.pet.project.shulzhenko.online.store.notification.service.dto.response.OrdersDtoResponse;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.Order;
import ru.pet.project.shulzhenko.online.store.notification.service.mapper.OrderMapper;
import ru.pet.project.shulzhenko.online.store.notification.service.repository.OrdersRepository;
import ru.pet.project.shulzhenko.online.store.notification.service.service.OrderService;

import java.util.UUID;

/**
 * Сервис для работы с заказами
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrdersRepository ordersRepository;
    private final OrderMapper orderMapper;

    /**
     * Метод для получения всех заказов
     *
     * @return поток заказов
     */
    @Override
    @Transactional(readOnly = true)
    public Flux<OrdersDtoResponse> getAllOrders() {
        log.info(LogType.ALL_ORDERS.getMessage());
        return ordersRepository.findAll()
                .map(orderMapper::toDto);
    }

    /**
     * Метод для получения заказов по id
     * @param orderId id заказа
     * @return поток заказов
     */
    @Override
    @Transactional(readOnly = true)
    public Flux<OrdersDtoResponse> getOrdersByOrderId(UUID orderId) {
        log.info(LogType.ALL_ORDERS_BY_ORDER_ID.getMessage(), orderId);
        return ordersRepository.findByOrderId(orderId)
                .map(orderMapper::toDto);
    }

    /**
     * Метод для получения заказов по id пользователя
     * @param userId id пользователя
     * @return поток заказов
     */
    @Override
    @Transactional(readOnly = true)
    public Flux<OrdersDtoResponse> getOrdersByUserId(UUID userId) {
        log.info(LogType.ALL_ORDERS_BY_USER_ID.getMessage(), userId);
        return ordersRepository.findByUserId(userId)
                .map(orderMapper::toDto);
    }

    /**
     * Метод для создания заказа
     * @param orderCreatedEvent данные о заказе
     * @return поток заказов
     */
    @Override
    @Transactional
    public Mono<Order> createOrder(OrderCreatedEvent orderCreatedEvent) {
        Order order = Order.builder()
                .orderId(orderCreatedEvent.getOrderId())
                .productId(orderCreatedEvent.getProductId())
                .quantity(orderCreatedEvent.getQuantity())
                .price(orderCreatedEvent.getPrice())
                .sale(orderCreatedEvent.getSale())
                .totalPrice(orderCreatedEvent.getTotalPrice())
                .userId(orderCreatedEvent.getUserId())
                .createdAt(orderCreatedEvent.getCreatedAt())
                .build();
        return ordersRepository.save(order)
                .doOnSubscribe(s -> log.info("Subscribe to save order"))
                .doOnNext(savedOrder -> log.info("Order saved successfully: {}", savedOrder.getId()))
                .doOnError(error -> log.error("Error saving order: {}", error.getMessage(), error))
                .doOnTerminate(() -> log.info("Save operation terminated"));
    }
}