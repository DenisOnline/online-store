package ru.pet.project.shulzhenko.online.store.order.service.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import ru.pet.project.shulzhenko.online.store.common.core.entity.Priceable;
import ru.pet.project.shulzhenko.online.store.common.core.exception.OrderException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;
import ru.pet.project.shulzhenko.online.store.order.service.dto.payload.OrderCreatedPayload;
import ru.pet.project.shulzhenko.online.store.order.service.dto.payload.OrderCreationErrorPayload;
import ru.pet.project.shulzhenko.online.store.order.service.dto.payload.OrderItemPayload;
import ru.pet.project.shulzhenko.online.store.order.service.dto.request.OrderDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.request.OrderItemDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.request.UpdateStatusOrderDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.response.OrderDtoResponse;
import ru.pet.project.shulzhenko.online.store.order.service.dto.response.OrderItemsDtoResponse;
import ru.pet.project.shulzhenko.online.store.order.service.entity.Order;
import ru.pet.project.shulzhenko.online.store.order.service.entity.OrderItem;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;
import ru.pet.project.shulzhenko.online.store.order.service.entity.Status;
import ru.pet.project.shulzhenko.online.store.order.service.grpc.ProductGrpsClient;
import ru.pet.project.shulzhenko.online.store.order.service.mapper.OrderMapper;
import ru.pet.project.shulzhenko.online.store.order.service.repository.OrderRepository;
import ru.pet.project.shulzhenko.online.store.order.service.service.OrderService;
import ru.pet.project.shulzhenko.online.store.order.service.service.RetryableTaskService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Сервисный класс для работы с заказами
 */
@Log4j2
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ProductGrpsClient productGrpsClient;
    private final RetryableTaskService retryableTaskService;

    /**
     * <p>Метод для создания заказа</p>
     * <p>Алгоритм работы:</p>
     * <i>1. Получаем заказы по grpc в checkAvailability</i>
     * <i>2. Проверяем, что заказов на складе хватает</i>
     * <i>3. Создаём слепок продуктов, полученных по grpc</i>
     * <i>4. Рассчитываем стоимость заказа с учетом скидок на конкретный товар и его кол-во в заказе</i>
     * <i>5. Формируем заказ</i>
     * <i>6. Связывает продукты с заказом</i>
     * <i>7. Сохраняем заказ в БД</i>
     * <i>8. Маппим и отдаём контроллеру готовый заказ</i>
     *
     * @param userId          id пользователя
     * @param orderDtoRequest данные заказа
     * @return данные заказа
     */
    @Override
    @Transactional
    public OrderDtoResponse createOrder(UUID userId, OrderDtoRequest orderDtoRequest) {
        log.info(LogType.CREATING_ORDER.getMessage(), userId);
        List<OrderItemDtoRequest> itemDtoRequests = orderDtoRequest.getOrderItemDtoRequests();
        Map<UUID, Integer> requestedQuantityMap = itemDtoRequests.stream()
                .collect(Collectors.toMap(
                        OrderItemDtoRequest::getProductId,
                        OrderItemDtoRequest::getQuantity
                ));
        List<OrderItemsDtoResponse> orderItemsFromInventory = productGrpsClient.checkAvailability(itemDtoRequests);
        log.info(LogType.CHECKING_AVAILABILITY_PRODUCT_IN_INVENTORY_SERVICE.getMessage());
        try {
            List<OrderItem> products = orderItemsFromInventory.stream()
                    .map(dto -> OrderItem.builder()
                            .productId(dto.getProductId())
                            .name(dto.getName())
                            .quantity(requestedQuantityMap.get(dto.getProductId()))
                            .price(dto.getPrice())
                            .sale(dto.getSale())
                            .totalPrice(calculateTotalPrice(dto))
                            .build()
                    ).toList();

            log.info(LogType.CALCULATING_ORDER_COST.getMessage(), userId);
            BigDecimal totalPrice = products.stream()
                    .map(this::calculateTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Order order = Order.builder()
                    .userId(userId)
                    .totalPrice(totalPrice)
                    .description(orderDtoRequest.getDescription())
                    .status(Status.RESERVED)
                    .createdAt(LocalDateTime.now())
                    .build();

            products.forEach(order::addItems);
            orderRepository.save(order);
            log.info(LogType.CREATING_ORDER_SUCCESS.getMessage(), order.getId());
            log.info(LogType.SENDING_EVENTS_TO_KAFKA.getMessage());
            OrderCreatedPayload orderCreatedPayload = orderMapper.toPayload(order);
            retryableTaskService.createRetryableTasks(
                    orderCreatedPayload,
                    List.of(
                            RetryableTaskType.SEND_WRITE_OFF_RESERVED_ITEMS_TO_SERVICE_INVENTORY,
                            RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION,
                            RetryableTaskType.SEND_NOTIFICATION_CREATED_ORDER_TO_SERVICE_NOTIFICATION
                    )
            );
            log.info(LogType.EVENTS_SEND_TO_KAFKA.getMessage());
            return orderMapper.toDto(order);
        } catch (Exception e) {
            log.error("Order creation failed. Need compensation", e);
            List<OrderItemPayload> payloads = orderItemsFromInventory.stream()
                    .map(orderMapper::toPayload)
                    .toList();
            retryableTaskService.createRetryableTasks(
                    payloads,
                    RetryableTaskType.SEND_COMPENSATION_RESERVED_ITEMS_TO_SERVICE_INVENTORY
            );
            BigDecimal totalPrice = orderItemsFromInventory.stream()
                    .map(this::calculateTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            OrderCreationErrorPayload errorPayload = OrderCreationErrorPayload.builder()
                    .userId(userId)
                    .totalPrice(totalPrice)
                    .build();
            retryableTaskService.createRetryableTask(
                    errorPayload,
                    RetryableTaskType.SEND_CREATED_ERROR_ORDER_TO_SERVICE_NOTIFICATION
            );
            throw e;
        }
    }

    /**
     * Метод для обновления статуса заказа
     *
     * @param orderId   идентификатор заказа
     * @param statusDto новый статус заказа
     * @return данные заказа с обновленным статусом
     * @throws OrderException если заказ не найден
     */
    @Override
    public OrderDtoResponse updateStatusOrder(UUID orderId, UpdateStatusOrderDtoRequest statusDto) throws OrderException {
        log.info(LogType.ORDER_STATUS_UPDATE_START.getMessage(), orderId, statusDto.getStatus());
        return orderRepository.findById(orderId)
                .map(order -> {
                    order.setStatus(statusDto.getStatus());
                    orderRepository.save(order);
                    log.info(LogType.ORDER_STATUS_UPDATED.getMessage(), order.getId(), order.getStatus());
                    return orderMapper.toDto(order);
                })
                .orElseThrow(() ->
                        new OrderException(ErrorType.NO_SUCH_ORDER_BY_UUID, orderId));
    }

    /**
     * Метода для расчета стоимости продукта с учетом скидки и количества продуктов
     *
     * @param product продукт имплементирующий интерфейс Priceable
     * @return стоимость продукта с учетом скидки и количества продуктов
     */
    private <T extends Priceable> BigDecimal calculateTotalPrice(T product) {
        return Optional.ofNullable(product)
                .map(p -> {
                    BigDecimal price = product.getPrice();
                    BigDecimal sale = product.getSale() != null ? product.getSale() : BigDecimal.ZERO;
                    int quantity = Math.max(product.getQuantity(), 0);

                    BigDecimal discount = price.multiply(sale)
                            .divide(BigDecimal.valueOf(100), 20, RoundingMode.HALF_UP);

                    return price.subtract(discount)
                            .multiply(BigDecimal.valueOf(quantity))
                            .setScale(2, RoundingMode.HALF_UP);
                })
                .orElse(BigDecimal.ZERO);
    }
}