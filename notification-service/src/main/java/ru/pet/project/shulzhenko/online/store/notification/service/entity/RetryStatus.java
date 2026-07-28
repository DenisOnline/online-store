package ru.pet.project.shulzhenko.online.store.notification.service.entity;

public enum RetryStatus {
    /**
     * Ожидает выполнения
     */
    PENDING,

    /**
     * Выполнено успешно
     */
    SUCCESS,

    /**
     * Попытки закончились
     */
    FAILED
}
