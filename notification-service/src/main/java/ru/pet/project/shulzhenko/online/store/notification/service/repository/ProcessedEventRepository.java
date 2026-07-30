package ru.pet.project.shulzhenko.online.store.notification.service.repository;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.ProcessedEvent;

import java.util.UUID;

/**
 * Репозиторий для работы с сущностью {@link ProcessedEvent}
 */
@Repository
public interface ProcessedEventRepository extends ReactiveCrudRepository<ProcessedEvent, UUID> {

    /**
     * Метод для вставки записи в таблицу, если она не существует
     * @param eventId идентификатор события
     * @return UUID идентификатор события
     */
    @Query("""
                INSERT INTO processed_event(id)
                VALUES (:eventId)
                ON CONFLICT DO NOTHING
                RETURNING id
            """)
    Mono<UUID> insertIfNotExists(UUID eventId);

}