package ru.pet.project.shulzhenko.online.store.common.core.entity;

import java.math.BigDecimal;

/**э
 * Интерфейс для сущности с ценой для метода расчета стоимости продукта с учетом скидки и количества продуктов
 */
public interface Priceable {
    BigDecimal getPrice();
    BigDecimal getSale();
    Integer getQuantity();
}
