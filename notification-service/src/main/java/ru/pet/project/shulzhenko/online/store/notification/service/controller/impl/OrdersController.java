package ru.pet.project.shulzhenko.online.store.notification.service.controller.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import ru.pet.project.shulzhenko.online.store.notification.service.controller.OrdersApi;
import ru.pet.project.shulzhenko.online.store.notification.service.dto.response.OrdersDtoResponse;
import ru.pet.project.shulzhenko.online.store.notification.service.service.OrderService;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping(value = "/api/orders")
@RequiredArgsConstructor
public class OrdersController implements OrdersApi {

    private final OrderService ordersService;


    /**
     * Вывод всей таблицы заказов
     * @return Flux<OrdersDtoResponse> - список всех заказов
     */
    @Override
    @GetMapping("/all")
    public Flux<OrdersDtoResponse> getAllOrders() {
        log.info(LogType.DEBUG_API_REQUEST.getMessage(), "GET: /api/orders/all");
        return ordersService.getAllOrders()
                .doOnComplete(() -> log.info(
                        LogType.DEBUG_API_RESPONSE.getMessage(), "GET: /api/orders/all")
                );
    }

    /**
     * Вывод всех покупок по одному заказу
     * @param orderId id заказа
     * @return Flux<OrdersDtoResponse> - список всех покупок по одному заказу
     */
    @Override
    @GetMapping("/by-order/{orderId}")
    public Flux<OrdersDtoResponse> getAllOrdersByOrderId(UUID orderId) {
        log.info(LogType.DEBUG_API_REQUEST.getMessage(), "GET: /api/orders/{}", orderId);
        return ordersService.getOrdersByOrderId(orderId)
                .doOnComplete(() -> log.info(
                        LogType.DEBUG_API_RESPONSE.getMessage(), "GET: /api/orders/{}", orderId)
                );
    }

    /**
     * Вывод всех покупок по одному юзеру
     * @param userId id юзера
     * @return Flux<OrdersDtoResponse> - список всех покупок по одному юзеру
     */
    @Override
    @GetMapping("/by-user/{userId}")
    public Flux<OrdersDtoResponse> getAllOrdersUserById(UUID userId) {
        log.info(LogType.DEBUG_API_REQUEST.getMessage(), "GET: /api/orders/{}", userId);
        return ordersService.getOrdersByUserId(userId)
                .doOnComplete(() -> log.info(
                        LogType.DEBUG_API_RESPONSE.getMessage(), "GET: /api/orders/{}", userId)
                );
    }
}