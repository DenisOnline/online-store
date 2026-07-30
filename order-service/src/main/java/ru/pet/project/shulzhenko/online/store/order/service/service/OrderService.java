package ru.pet.project.shulzhenko.online.store.order.service.service;

import ru.pet.project.shulzhenko.online.store.order.service.dto.request.OrderDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.request.UpdateStatusOrderDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.response.OrderDtoResponse;
import ru.pet.project.shulzhenko.online.store.common.core.exception.OrderException;

import java.util.UUID;

/**
 * Интерфейс сервиса заказов.
 */
public interface OrderService {

     /**
      * Создает заказ для пользователя.
      * @param userId идентификатор пользователя
      * @param orderDtoRequest данные заказа
      * @return созданный заказ
      */
     OrderDtoResponse createOrder(UUID userId, OrderDtoRequest orderDtoRequest);

     /**
      * Обновляет статус заказа по его уникальному идентификатору.
      *
      * @param orderId идентификатор заказа
      * @param statusDto новый статус заказа
      * @return обновлённый заказ
      * @throws OrderException если заказ не найден
      */
     OrderDtoResponse updateStatusOrder(UUID orderId, UpdateStatusOrderDtoRequest statusDto) throws OrderException;
}