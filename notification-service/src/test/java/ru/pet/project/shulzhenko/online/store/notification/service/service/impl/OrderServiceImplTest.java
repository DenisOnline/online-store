package ru.pet.project.shulzhenko.online.store.notification.service.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.OrderCreatedEvent;
import ru.pet.project.shulzhenko.online.store.notification.service.dto.response.OrdersDtoResponse;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.Order;
import ru.pet.project.shulzhenko.online.store.notification.service.mapper.OrderMapper;
import ru.pet.project.shulzhenko.online.store.notification.service.repository.OrdersRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link OrderServiceImpl}.
 *
 * <p><b>Важно про {@code @Transactional} на unit-уровне:</b> сама транзакционность
 * (то, что метод реально оборачивается в {@code TransactionalOperator} через AOP-прокси)
 * здесь НЕ проверяется и не может быть проверена — в юнит-тесте сервис создаётся
 * через {@code new OrderServiceImpl(...)} напрямую, без прокси Spring AOP, поэтому
 * аннотация {@code @Transactional} тут попросту не участвует в выполнении.
 * Чтобы реально убедиться, что транзакция накатывается/откатывается — нужен
 * интеграционный тест с поднятым Spring-контекстом и Testcontainers (реальная БД),
 * где можно проверить, например, что при ошибке после {@code save()} запись не
 * закоммитилась. Здесь же тестируется только бизнес-логика: маппинг, построение
 * сущности, обработка ошибок репозитория.
 *
 * <p><b>Предположения о неизвестных сигнатурах</b> (поправьте под реальный проект):
 * <ul>
 *     <li>{@code OrderCreatedEvent} — POJO/record с геттерами
 *     {@code getOrderId/getProductId/getQuantity/getPrice/getSale/getTotalPrice/getUserId/getCreatedAt}.
 *     Тип {@code getCreatedAt()} предположен как {@code Instant} — если у вас
 *     {@code LocalDateTime} (как в {@code OrdersDtoResponse}), поправьте импорт и вызов
 *     {@code Instant.now()} на {@code LocalDateTime.now()} в тестах {@code createOrder()}.</li>
 *     <li>{@code Order} — {@code @Builder}-сущность с полем {@code id} (генерируется БД) и
 *     геттером {@code getId()}; тип {@code createdAt} должен совпадать с {@code OrderCreatedEvent}.</li>
 *     <li>{@code OrdersDtoResponse} — подтверждено: {@code @Builder} (без {@code @AllArgsConstructor},
 *     конструктор package-private -> создаём только через {@code builder()}), поля
 *     {@code id, orderId, productId, quantity, price, sale, totalPrice, userId, createdAt (LocalDateTime)}.</li>
 *     <li>{@code OrdersRepository.findByOrderId(UUID)} и {@code findByUserId(UUID)} ->
 *     {@code Flux<Order>}.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderServiceImpl — unit тесты")
class OrderServiceImplTest {

    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final UUID USER_ID = UUID.randomUUID();

    @Mock
    private OrdersRepository ordersRepository;

    @Mock
    private OrderMapper orderMapper;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(ordersRepository, orderMapper);
    }

    @Nested
    @DisplayName("getAllOrders()")
    class GetAllOrdersTests {

        @Test
        @DisplayName("позитивный: репозиторий возвращает заказы -> все мапятся в DTO")
        void getAllOrders_shouldReturnMappedOrders() {
            Order order1 = Order.builder().id(UUID.randomUUID()).orderId(ORDER_ID).build();
            Order order2 = Order.builder().id(UUID.randomUUID()).orderId(UUID.randomUUID()).build();
            OrdersDtoResponse dto1 = OrdersDtoResponse.builder()
                    .id(UUID.randomUUID())
                    .orderId(order1.getOrderId())
                    .productId(PRODUCT_ID)
                    .quantity(1)
                    .userId(USER_ID)
                    .build();
            OrdersDtoResponse dto2 = OrdersDtoResponse.builder()
                    .id(UUID.randomUUID())
                    .orderId(order2.getOrderId())
                    .productId(PRODUCT_ID)
                    .quantity(2)
                    .userId(USER_ID)
                    .build();

            when(ordersRepository.findAll()).thenReturn(Flux.just(order1, order2));
            when(orderMapper.toDto(order1)).thenReturn(dto1);
            when(orderMapper.toDto(order2)).thenReturn(dto2);

            StepVerifier.create(orderService.getAllOrders())
                    .expectNext(dto1, dto2)
                    .verifyComplete();
        }

        @Test
        @DisplayName("позитивный: заказов нет -> пустой Flux без ошибок")
        void getAllOrders_shouldReturnEmptyFlux_whenNoOrders() {
            when(ordersRepository.findAll()).thenReturn(Flux.empty());

            StepVerifier.create(orderService.getAllOrders())
                    .verifyComplete();
        }

        @Test
        @DisplayName("негативный: ошибка репозитория пробрасывается наверх")
        void getAllOrders_shouldPropagateError_whenRepositoryFails() {
            when(ordersRepository.findAll()).thenReturn(Flux.error(new RuntimeException("db error")));

            StepVerifier.create(orderService.getAllOrders())
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("db error"))
                    .verify();
        }
    }

    @Nested
    @DisplayName("getOrdersByOrderId()")
    class GetOrdersByOrderIdTests {

        @Test
        @DisplayName("позитивный: заказы найдены по orderId -> мапятся в DTO")
        void getOrdersByOrderId_shouldReturnMappedOrders() {
            Order order = Order.builder().id(UUID.randomUUID()).orderId(ORDER_ID).build();
            OrdersDtoResponse dto = OrdersDtoResponse.builder()
                    .id(UUID.randomUUID())
                    .orderId(ORDER_ID)
                    .productId(PRODUCT_ID)
                    .quantity(1)
                    .userId(USER_ID)
                    .build();

            when(ordersRepository.findByOrderId(ORDER_ID)).thenReturn(Flux.just(order));
            when(orderMapper.toDto(order)).thenReturn(dto);

            StepVerifier.create(orderService.getOrdersByOrderId(ORDER_ID))
                    .expectNext(dto)
                    .verifyComplete();
        }

        @Test
        @DisplayName("позитивный: заказы по orderId не найдены -> пустой Flux")
        void getOrdersByOrderId_shouldReturnEmptyFlux_whenNotFound() {
            when(ordersRepository.findByOrderId(ORDER_ID)).thenReturn(Flux.empty());

            StepVerifier.create(orderService.getOrdersByOrderId(ORDER_ID))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("getOrdersByUserId()")
    class GetOrdersByUserIdTests {

        @Test
        @DisplayName("позитивный: заказы найдены по userId -> мапятся в DTO")
        void getOrdersByUserId_shouldReturnMappedOrders() {
            Order order1 = Order.builder().id(UUID.randomUUID()).orderId(ORDER_ID).userId(USER_ID).build();
            Order order2 = Order.builder().id(UUID.randomUUID()).orderId(UUID.randomUUID()).userId(USER_ID).build();
            OrdersDtoResponse dto1 = OrdersDtoResponse.builder()
                    .id(UUID.randomUUID())
                    .orderId(order1.getOrderId())
                    .productId(PRODUCT_ID)
                    .quantity(1)
                    .userId(USER_ID)
                    .build();
            OrdersDtoResponse dto2 = OrdersDtoResponse.builder()
                    .id(UUID.randomUUID())
                    .orderId(order2.getOrderId())
                    .productId(PRODUCT_ID)
                    .quantity(2)
                    .userId(USER_ID)
                    .build();

            when(ordersRepository.findByUserId(USER_ID)).thenReturn(Flux.just(order1, order2));
            when(orderMapper.toDto(order1)).thenReturn(dto1);
            when(orderMapper.toDto(order2)).thenReturn(dto2);

            StepVerifier.create(orderService.getOrdersByUserId(USER_ID))
                    .expectNext(dto1, dto2)
                    .verifyComplete();
        }

        @Test
        @DisplayName("негативный: ошибка репозитория пробрасывается наверх")
        void getOrdersByUserId_shouldPropagateError_whenRepositoryFails() {
            when(ordersRepository.findByUserId(USER_ID))
                    .thenReturn(Flux.error(new RuntimeException("db error")));

            StepVerifier.create(orderService.getOrdersByUserId(USER_ID))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("db error"))
                    .verify();
        }
    }

    @Nested
    @DisplayName("createOrder()")
    class CreateOrderTests {

        private OrderCreatedEvent buildEvent() {
            return OrderCreatedEvent.builder()
                    .orderId(ORDER_ID)
                    .productId(PRODUCT_ID)
                    .quantity(2)
                    .price(BigDecimal.valueOf(100))
                    .sale(BigDecimal.ZERO)
                    .totalPrice(BigDecimal.valueOf(200))
                    .userId(USER_ID)
                    .createdAt(LocalDateTime.now())
                    .build();
        }

        @Test
        @DisplayName("позитивный: заказ корректно строится из события и сохраняется")
        void createOrder_shouldBuildOrderFromEventAndSave() {
            OrderCreatedEvent event = buildEvent();
            Order savedOrder = Order.builder()
                    .id(UUID.randomUUID())
                    .orderId(event.getOrderId())
                    .productId(event.getProductId())
                    .quantity(event.getQuantity())
                    .price(event.getPrice())
                    .sale(event.getSale())
                    .totalPrice(event.getTotalPrice())
                    .userId(event.getUserId())
                    .createdAt(event.getCreatedAt())
                    .build();

            when(ordersRepository.save(any(Order.class))).thenReturn(Mono.just(savedOrder));

            StepVerifier.create(orderService.createOrder(event))
                    .expectNext(savedOrder)
                    .verifyComplete();

            ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
            verify(ordersRepository).save(captor.capture());

            Order captured = captor.getValue();
            assertThat(captured.getOrderId()).isEqualTo(event.getOrderId());
            assertThat(captured.getProductId()).isEqualTo(event.getProductId());
            assertThat(captured.getQuantity()).isEqualTo(event.getQuantity());
            assertThat(captured.getPrice()).isEqualTo(event.getPrice());
            assertThat(captured.getSale()).isEqualTo(event.getSale());
            assertThat(captured.getTotalPrice()).isEqualTo(event.getTotalPrice());
            assertThat(captured.getUserId()).isEqualTo(event.getUserId());
            assertThat(captured.getCreatedAt()).isEqualTo(event.getCreatedAt());
        }

        @Test
        @DisplayName("негативный: ошибка сохранения пробрасывается наверх")
        void createOrder_shouldPropagateError_whenSaveFails() {
            OrderCreatedEvent event = buildEvent();

            when(ordersRepository.save(any(Order.class)))
                    .thenReturn(Mono.error(new RuntimeException("db connection lost")));

            StepVerifier.create(orderService.createOrder(event))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("db connection lost"))
                    .verify();
        }
    }
}