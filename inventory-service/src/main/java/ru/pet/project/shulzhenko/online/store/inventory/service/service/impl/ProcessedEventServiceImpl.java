package ru.pet.project.shulzhenko.online.store.inventory.service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.pet.project.shulzhenko.online.store.inventory.service.repository.ProcessedEventRepository;
import ru.pet.project.shulzhenko.online.store.inventory.service.service.ProcessedEventService;

import java.util.UUID;

/**
 * Сервис для работы с событиями
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProcessedEventServiceImpl implements ProcessedEventService {

    private final ProcessedEventRepository processedEventRepository;

    /**
     * Метод для проверки, создавалось ли событие ранее
     * @param eventId UUID события
     * @return true, если событие создавалось ранее
     */
    @Override
    public boolean hasCreatedProcessedEvent(UUID eventId) {
        return processedEventRepository.insertIfNotExists(eventId) > 0;
    }
}