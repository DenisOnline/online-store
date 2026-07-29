package ru.pet.project.shulzhenko.online.store.notification.service.entity;

import org.springframework.data.relational.core.mapping.Table;
import org.springframework.data.annotation.Id;
import lombok.*;

import java.util.UUID;

@Setter
@Getter
@Builder
@Table("processed_event")
@AllArgsConstructor
@RequiredArgsConstructor
public class ProcessedEvent {

    @Id
    private UUID id;

}