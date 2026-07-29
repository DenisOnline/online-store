package ru.pet.project.shulzhenko.online.store.order.service.entity;

/**
 * Перечисление статусов заказа.
 *
 * <ul>
 *     <li>CREATED — заказ создан</li>
 *     <li>IN_PROGRESS — заказ в обработке</li>
 *     <li>COMPLETED — заказ выполнен</li>
 * </ul>
 */
public enum Status {
    CREATED,
    RESERVED,
    IN_PROGRESS,
    CANCELLED,
    COMPLETED
}