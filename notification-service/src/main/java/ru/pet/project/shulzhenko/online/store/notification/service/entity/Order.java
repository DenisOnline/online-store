package ru.pet.project.shulzhenko.online.store.notification.service.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("orders")
public class Order {

    /**
     * Идентификатор
     */
    @Id
    private UUID id;

    /**
     * Идентификатор заказа
     */
    @Column("order_id")
    private UUID orderId;

    /**
     * Идентификатор продукта
     */
    @Column("product_id")
    private UUID productId;

    /**
     * Количество продукта
     */
    @Column()
    private Integer quantity;

    /**
     * Стоимость продукта
     */
    @Column()
    private BigDecimal price;

    /**
     * Скидка на продукт
     */
    @Column
    private BigDecimal sale;

    /**
     * Сумма к оплате с учетом скидки
     */
    @Column("total_price")
    private BigDecimal totalPrice;

    /**
     * Идентификатор пользователя
     */
    @Column("user_id")
    private UUID userId;

    /**
     * Дата создания заказа
     */
    @Column("created_at")
    private LocalDateTime createdAt;
}