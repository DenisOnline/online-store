package ru.pet.project.shulzhenko.online.store.inventory.service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.util.UUID;

/**
 * Сущность обработанного события
 */
@Entity
@Setter
@Getter
@Builder
@Table(name = "processed_event")
@AllArgsConstructor
@RequiredArgsConstructor
public class ProcessedEvent {

    /**
     * Идентификатор события
     */
    @Id
    private UUID id;

}