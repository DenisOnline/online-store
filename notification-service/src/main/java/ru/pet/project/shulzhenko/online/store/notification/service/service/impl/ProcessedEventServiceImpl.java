package ru.pet.project.shulzhenko.online.store.notification.service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.notification.service.repository.ProcessedEventRepository;
import ru.pet.project.shulzhenko.online.store.notification.service.service.ProcessedEventService;

import java.util.UUID;

/**
 * Сервис для проверки, было ли уже обработано событие
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProcessedEventServiceImpl implements ProcessedEventService {

    private final ProcessedEventRepository processedEventRepository;

    /**
     * Метод проверяет, было ли уже обработано событие
     *
     * @param eventId
     * @return
     */
    @Override
    public Mono<Boolean> tryMarkAsProcessed(UUID eventId) {
        log.info("проверка события {}", eventId);
        return processedEventRepository.insertIfNotExists(eventId)
                .map(id -> true)
                .defaultIfEmpty(false);
    }
}