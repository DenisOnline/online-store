package ru.pet.project.shulzhenko.online.store.inventory.service.service;

import java.util.UUID;

/**
 * Сервис для работы с событиями
 */
public interface ProcessedEventService {

    /**
     * Метод для проверки, создавалось ли событие ранее
     * @param eventId UUID события
     * @return true, если событие создавалось ранее
     */
    boolean hasCreatedProcessedEvent(UUID eventId);

}