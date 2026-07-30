package ru.pet.project.shulzhenko.online.store.inventory.service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import ru.pet.project.shulzhenko.online.store.common.core.entity.BaseEntity;

import java.math.BigDecimal;

/**
 * Энтити для продуктов
 */
@Entity
@Setter
@Getter
@Table(name = "products")
@AllArgsConstructor
@RequiredArgsConstructor
public class Product extends BaseEntity {

    /**
     * Название продукта
     */
    @Column(nullable = false)
    private String name;

    /**
     * Количество продукта в наличии
     */
    @Column(nullable = false)
    private int quantity;

    /**
     * Количество зарезервированного продукта
     */
    @Column(nullable = false)
    private Integer reserved;

    /**
     * Стоимость продукта
     */
    @Column(nullable = false)
    private BigDecimal price;

    /**
     * Скидка на продукт
     */
    @Column(nullable = false)
    private BigDecimal sale;
}