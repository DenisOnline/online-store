package ru.pet.project.shulzhenko.online.store.order.service.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.pet.project.shulzhenko.online.store.common.core.exception.OrderException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;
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
import ru.pet.project.shulzhenko.online.store.order.service.service.RetryableTaskService;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link OrderServiceImpl} (модуль order-service).
 *
 * <p><b>Стратегия работы с неизвестными DTO/payload-классами</b>: для классов,
 * чей полный код не был предоставлен ({@code OrderDtoResponse},
 * {@code OrderCreatedPayload}, {@code OrderItemPayload},
 * {@code OrderItemsDtoResponse}, {@code UpdateStatusOrderDtoRequest}), вместо
 * попытки угадать структуру builder'а используется {@code Mockito.mock(...)} —
 * это позволяет застабить нужные геттеры без риска ошибки компиляции на
 * несуществующих полях/методах. Для классов с полностью известным кодом
 * ({@code Order}, {@code OrderItem}, {@code OrderDtoRequest},
 * {@code OrderItemDtoRequest}) используются реальные объекты через
 * {@code builder()}/сеттеры.
 *
 * <p><b>Предположение</b>: {@code OrderCreationErrorPayload} (создаётся самим
 * продовым кодом, не тестом) имеет геттеры {@code getUserId()}/{@code getTotalPrice()},
 * соответствующие полям, которые заполняет {@code OrderServiceImpl} в catch-блоке.
 *
 * <p><b>Важно про {@code @Transactional} на unit-уровне:</b> транзакционность
 * здесь не тестируется — сервис создаётся напрямую через
 * {@code new OrderServiceImpl(...)}, без AOP-прокси Spring.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderServiceImpl (order-service) — unit тесты")
class OrderServiceImplTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final UUID ORDER_ID = UUID.randomUUID();

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private ProductGrpsClient productGrpsClient;

    @Mock
    private RetryableTaskService retryableTaskService;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(orderRepository, orderMapper, productGrpsClient, retryableTaskService);
    }

    private OrderItemDtoRequest buildItemRequest(UUID productId, int quantity) {
        OrderItemDtoRequest request = new OrderItemDtoRequest();
        request.setProductId(productId);
        request.setQuantity(quantity);
        return request;
    }

    private OrderItemsDtoResponse mockInventoryItem(UUID productId, String name, BigDecimal price, BigDecimal sale, int quantity) {
        OrderItemsDtoResponse dto = mock(OrderItemsDtoResponse.class);
        when(dto.getProductId()).thenReturn(productId);
        when(dto.getName()).thenReturn(name);
        when(dto.getPrice()).thenReturn(price);
        when(dto.getSale()).thenReturn(sale);
        when(dto.getQuantity()).thenReturn(quantity);
        return dto;
    }

    @Nested
    @DisplayName("createOrder()")
    class CreateOrderTests {

        @Test
        @DisplayName("позитивный: товар доступен -> заказ создаётся, сохраняется, отправляются retryable-задачи")
        void createOrder_shouldCreateOrder_whenInventoryConfirmsAvailability() {
            OrderItemDtoRequest itemRequest = buildItemRequest(PRODUCT_ID, 3);
            OrderDtoRequest orderDtoRequest = OrderDtoRequest.builder()
                    .description("Тестовый заказ")
                    .orderItemDtoRequests(List.of(itemRequest))
                    .build();

            OrderItemsDtoResponse inventoryItem = mockInventoryItem(
                    PRODUCT_ID, "Test product", BigDecimal.valueOf(100), BigDecimal.valueOf(10), 3
            );

            OrderCreatedPayload createdPayload = mock(OrderCreatedPayload.class);
            OrderDtoResponse responseDto = mock(OrderDtoResponse.class);

            when(productGrpsClient.checkAvailability(List.of(itemRequest))).thenReturn(List.of(inventoryItem));
            when(orderMapper.toPayload(any(Order.class))).thenReturn(createdPayload);
            when(orderMapper.toDto(any(Order.class))).thenReturn(responseDto);

            OrderDtoResponse result = orderService.createOrder(USER_ID, orderDtoRequest);

            assertThat(result).isSameAs(responseDto);

            ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
            verify(orderRepository).save(orderCaptor.capture());
            Order savedOrder = orderCaptor.getValue();

            assertThat(savedOrder.getUserId()).isEqualTo(USER_ID);
            assertThat(savedOrder.getDescription()).isEqualTo("Тестовый заказ");
            assertThat(savedOrder.getStatus()).isEqualTo(Status.RESERVED);
            // (100 - 100*10/100) * 3 = 90 * 3 = 270.00
            assertThat(savedOrder.getTotalPrice()).isEqualByComparingTo(BigDecimal.valueOf(270).setScale(2));
            assertThat(savedOrder.getItems()).hasSize(1);
            assertThat(savedOrder.getItems().getFirst().getProductId()).isEqualTo(PRODUCT_ID);
            assertThat(savedOrder.getItems().getFirst().getQuantity()).isEqualTo(3);
            assertThat(savedOrder.getItems().getFirst().getOrder()).isSameAs(savedOrder);

            verify(retryableTaskService).createRetryableTasks(
                    eq(createdPayload),
                    eq(List.of(
                            RetryableTaskType.SEND_WRITE_OFF_RESERVED_ITEMS_TO_SERVICE_INVENTORY,
                            RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION,
                            RetryableTaskType.SEND_NOTIFICATION_CREATED_ORDER_TO_SERVICE_NOTIFICATION
                    ))
            );
            verify(retryableTaskService, never()).createRetryableTask(any(), any(RetryableTaskType.class));
        }

        @Test
        @DisplayName("негативный: gRPC-клиент недоступен -> ошибка пробрасывается наверх, заказ не сохраняется")
        void createOrder_shouldPropagateError_whenInventoryClientFails() {
            OrderItemDtoRequest itemRequest = buildItemRequest(PRODUCT_ID, 1);
            OrderDtoRequest orderDtoRequest = OrderDtoRequest.builder()
                    .description("Тестовый заказ")
                    .orderItemDtoRequests(List.of(itemRequest))
                    .build();

            when(productGrpsClient.checkAvailability(List.of(itemRequest)))
                    .thenThrow(new RuntimeException("inventory-service недоступен"));

            assertThatThrownBy(() -> orderService.createOrder(USER_ID, orderDtoRequest))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("inventory-service недоступен");

            verify(orderRepository, never()).save(any());
            // компенсация не запускается — ошибка произошла ДО входа в try-блок с резервированием
            verify(retryableTaskService, never()).createRetryableTasks(anyList(), any(RetryableTaskType.class));
        }

        @Test
        @DisplayName("негативный: ошибка при сохранении заказа -> запускается компенсация, ошибка пробрасывается")
        void createOrder_shouldTriggerCompensation_whenSaveFails() {
            OrderItemDtoRequest itemRequest = buildItemRequest(PRODUCT_ID, 2);
            OrderDtoRequest orderDtoRequest = OrderDtoRequest.builder()
                    .description("Тестовый заказ")
                    .orderItemDtoRequests(List.of(itemRequest))
                    .build();

            OrderItemsDtoResponse inventoryItem = mockInventoryItem(
                    PRODUCT_ID, "Test product", BigDecimal.valueOf(50), BigDecimal.ZERO, 2
            );
            OrderItemPayload itemPayload = mock(OrderItemPayload.class);

            when(productGrpsClient.checkAvailability(List.of(itemRequest))).thenReturn(List.of(inventoryItem));
            when(orderRepository.save(any(Order.class))).thenThrow(new RuntimeException("db connection lost"));
            when(orderMapper.toPayload(inventoryItem)).thenReturn(itemPayload);

            assertThatThrownBy(() -> orderService.createOrder(USER_ID, orderDtoRequest))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("db connection lost");

            // компенсация зарезервированных товаров
            verify(retryableTaskService).createRetryableTasks(
                    List.of(itemPayload),
                    RetryableTaskType.SEND_COMPENSATION_RESERVED_ITEMS_TO_SERVICE_INVENTORY
            );

            // уведомление об ошибке создания заказа с корректными userId/totalPrice
            ArgumentCaptor<OrderCreationErrorPayload> errorCaptor = ArgumentCaptor.forClass(OrderCreationErrorPayload.class);
            verify(retryableTaskService).createRetryableTask(
                    errorCaptor.capture(),
                    eq(RetryableTaskType.SEND_CREATED_ERROR_ORDER_TO_SERVICE_NOTIFICATION)
            );
            // (50 - 0) * 2 = 100.00
            assertThat(errorCaptor.getValue().getUserId()).isEqualTo(USER_ID);
            assertThat(errorCaptor.getValue().getTotalPrice()).isEqualByComparingTo(BigDecimal.valueOf(100).setScale(2));

            // успешный путь не выполнялся
            verify(orderMapper, never()).toPayload(any(Order.class));
            verify(retryableTaskService, never()).createRetryableTasks(any(), anyList());
        }
    }

    @Nested
    @DisplayName("updateStatusOrder()")
    class UpdateStatusOrderTests {

        @Test
        @DisplayName("позитивный: заказ найден -> статус обновляется и сохраняется")
        void updateStatusOrder_shouldUpdateStatus_whenOrderExists() {
            Order existingOrder = Order.builder()
                    .id(ORDER_ID)
                    .userId(USER_ID)
                    .status(Status.RESERVED)
                    .build();

            UpdateStatusOrderDtoRequest statusDto = mock(UpdateStatusOrderDtoRequest.class);
            when(statusDto.getStatus()).thenReturn(Status.RESERVED);

            OrderDtoResponse responseDto = mock(OrderDtoResponse.class);

            when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(existingOrder));
            when(orderMapper.toDto(existingOrder)).thenReturn(responseDto);

            OrderDtoResponse result = orderService.updateStatusOrder(ORDER_ID, statusDto);

            assertThat(result).isSameAs(responseDto);
            assertThat(existingOrder.getStatus()).isEqualTo(Status.RESERVED);
            verify(orderRepository).save(existingOrder);
        }

        @Test
        @DisplayName("негативный: заказ не найден -> OrderException NO_SUCH_ORDER_BY_UUID, сохранение не выполняется")
        void updateStatusOrder_shouldThrow_whenOrderNotFound() {
            UpdateStatusOrderDtoRequest statusDto = mock(UpdateStatusOrderDtoRequest.class);

            when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.updateStatusOrder(ORDER_ID, statusDto))
                    .isInstanceOf(OrderException.class)
                    .satisfies(ex -> assertThat(((OrderException) ex).getErrorType())
                            .isEqualTo(ErrorType.NO_SUCH_ORDER_BY_UUID));

            verify(orderRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("calculateTotalPrice() — приватный метод, тестируется через рефлексию")
    class CalculateTotalPriceTests {

        private BigDecimal invokeCalculateTotalPrice(Object product) throws Exception {
            Method method = OrderServiceImpl.class.getDeclaredMethod("calculateTotalPrice",
                    ru.pet.project.shulzhenko.online.store.common.core.entity.Priceable.class);
            method.setAccessible(true);
            return (BigDecimal) method.invoke(orderService, product);
        }

        @Test
        @DisplayName("позитивный: цена корректно уменьшается на процент скидки и умножается на количество")
        void calculateTotalPrice_shouldApplyDiscountAndMultiplyByQuantity() throws Exception {
            OrderItem item = OrderItem.builder()
                    .price(BigDecimal.valueOf(200))
                    .sale(BigDecimal.valueOf(25))
                    .quantity(2)
                    .build();

            BigDecimal result = invokeCalculateTotalPrice(item);

            // (200 - 200*25/100) * 2 = 150 * 2 = 300.00
            assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(300).setScale(2));
        }

        @Test
        @DisplayName("позитивный: sale = null трактуется как отсутствие скидки")
        void calculateTotalPrice_shouldTreatNullSaleAsZero() throws Exception {
            OrderItem item = OrderItem.builder()
                    .price(BigDecimal.valueOf(100))
                    .sale(null)
                    .quantity(1)
                    .build();

            BigDecimal result = invokeCalculateTotalPrice(item);

            assertThat(result).isEqualByComparingTo(BigDecimal.valueOf(100).setScale(2));
        }

        @Test
        @DisplayName("позитивный: отрицательное количество приравнивается к нулю")
        void calculateTotalPrice_shouldClampNegativeQuantityToZero() throws Exception {
            OrderItem item = OrderItem.builder()
                    .price(BigDecimal.valueOf(100))
                    .sale(BigDecimal.ZERO)
                    .quantity(-5)
                    .build();

            BigDecimal result = invokeCalculateTotalPrice(item);

            assertThat(result).isEqualByComparingTo(BigDecimal.ZERO.setScale(2));
        }

        @Test
        @DisplayName("негативный: null вместо продукта -> возвращается ZERO без исключения")
        void calculateTotalPrice_shouldReturnZero_whenProductIsNull() throws Exception {
            BigDecimal result = invokeCalculateTotalPrice(null);

            assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }
}