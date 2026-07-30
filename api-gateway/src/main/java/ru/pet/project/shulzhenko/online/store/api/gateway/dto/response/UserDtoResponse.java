package ru.pet.project.shulzhenko.online.store.api.gateway.dto.response;

import ru.pet.project.shulzhenko.online.store.api.gateway.entity.Role;

import java.util.UUID;

/**
 * Краткий DTO для передачи информации о пользователе.
 *
 * <p>Используется, когда необходимо предоставить минимальные данные о пользователе,
 * например, в списках пользователей.</p>
 *
 * <p>Поля:</p>
 * <ul>
 *     <li>id — уникальный идентификатор пользователя</li>
 *     <li>username — имя пользователя</li>
 *     <li>role — роль пользователя ({@link Role})</li>
 * </ul>
 */
public record UserDtoResponse(

        UUID id,

        String username,

        String email,

        Role role

) {
}