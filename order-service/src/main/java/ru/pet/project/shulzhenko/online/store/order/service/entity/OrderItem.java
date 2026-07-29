package ru.pet.project.shulzhenko.online.store.order.service.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.pet.project.shulzhenko.online.store.common.core.entity.Priceable;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Сущность продукта в заказе. Хранятся актуальные данные о продукте в момент заказа
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "order_items")
public class OrderItem implements Priceable {

    /**
     * Идентификатор
     */
    @Id
    @GeneratedValue
    private UUID id;

    /**
     * Идентификатор продукта
     */
    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /**
     * Название продукта
     */
    @Column(nullable = false)
    private String name;

    /**
     * Количество продукта в наличии
     */
    @Column(nullable = false)
    private Integer quantity;

    /**
     * Стоимость продукта
     */
    @Column(nullable = false)
    private BigDecimal price;

    /**
     * Скидка на продукт
     */
    @Column
    private BigDecimal sale;

    /**
     * Сумма к оплате с учетом скидки
     */
    @Column(name = "total_price", nullable = false)
    private BigDecimal totalPrice;
}