package ru.pet.project.shulzhenko.online.store.order.service.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import ru.pet.project.shulzhenko.online.store.order.service.dto.request.OrderDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.request.UpdateStatusOrderDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.response.OrderDtoResponse;

import java.util.UUID;

/**
 * Интерфейс для работы с заказами
 */
public interface OrderApi {

    /**
     * Метод создания заказа.
     *
     * @param orderDtoRequest данные заказа
     * @param userId          id пользователя
     * @return данные заказа
     */
    ResponseEntity<OrderDtoResponse> createOrder(
            @Valid @RequestBody OrderDtoRequest orderDtoRequest,
            @RequestHeader("X-User_Id") UUID userId
    );
}