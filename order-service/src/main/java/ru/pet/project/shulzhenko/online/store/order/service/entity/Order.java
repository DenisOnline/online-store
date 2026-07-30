package ru.pet.project.shulzhenko.online.store.order.service.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Сущность заказа в БД
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "orders")
public class Order {

    /**
     * UUID заказа
     */
    @Id
    @GeneratedValue
    private UUID id;

    /**
     * UUID пользователя
     */
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    /**
     * Описание заказа
     */
    @Column(name = "description", nullable = false)
    private String description;

    /**
     * Статус заказа, по умолчанию CREATED
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;

    /**
     * Стоимость заказа
     */
    @Column(name = "total_price", nullable = false)
    private BigDecimal totalPrice;

    /**
     * Дата создания заказа
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Список товаров в заказе
     */
    @Builder.Default
    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY,
            orphanRemoval = true
    )
    private List<OrderItem> items = new ArrayList<>();

    /**
     * Добавление товара в заказ
     * @param item товар
     */
    public void addItems(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }
}