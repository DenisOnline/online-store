package ru.pet.project.shulzhenko.online.store.inventory.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.pet.project.shulzhenko.online.store.inventory.service.entity.ProcessedEvent;

import java.util.UUID;

/**
 * Репозиторий для работы с сущностью {@link ProcessedEvent}.
 */
@Repository
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, UUID> {

    /**
     * Метод для вставки записи в таблицу, если она не существует.
     * @param id UUID события
     * @return количество вставленных записей
     */
    @Modifying
    @Query(value = """
        INSERT INTO processed_event(id)
        VALUES (:id)
        ON CONFLICT DO NOTHING
        """, nativeQuery = true)
    int insertIfNotExists(UUID id);

}