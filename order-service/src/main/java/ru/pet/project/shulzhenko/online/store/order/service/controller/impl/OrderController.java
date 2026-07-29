package ru.pet.project.shulzhenko.online.store.order.service.controller.impl;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import ru.pet.project.shulzhenko.online.store.order.service.controller.OrderApi;
import ru.pet.project.shulzhenko.online.store.order.service.service.OrderService;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;
import ru.pet.project.shulzhenko.online.store.order.service.dto.request.OrderDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.request.UpdateStatusOrderDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.response.OrderDtoResponse;

import java.util.UUID;

/**
 * Контроллер обработки заказов.
 * <p>Обрабатывает запросы по пути <b>/api/orders</b></p>
 */
@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/order")
public class OrderController implements OrderApi {

    private final OrderService orderService;

    /**
     * Метод создания заказа.
     * @param orderDtoRequest данные заказа
     * @param userId id пользователя
     * @return данные заказа
     */
    @Override
    @PostMapping
    @Transactional
    public ResponseEntity<OrderDtoResponse> createOrder(
            @Valid @RequestBody OrderDtoRequest orderDtoRequest,
            @RequestHeader("X-User-Id") UUID userId
    ) {
        log.info(LogType.DEBUG_API_REQUEST.getMessage(), "POST: /api/order");
        OrderDtoResponse orderDtoResponse = orderService.createOrder(userId, orderDtoRequest);
        log.info(LogType.DEBUG_API_RESPONSE.getMessage(), "POST: /api/order");
        return ResponseEntity.ok(orderDtoResponse);
    }
}
