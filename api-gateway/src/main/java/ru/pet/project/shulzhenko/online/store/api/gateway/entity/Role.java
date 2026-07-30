package ru.pet.project.shulzhenko.online.store.api.gateway.entity;

import org.springframework.security.core.GrantedAuthority;

/**
 * Enum для хранения ролей пользователей
 */
public enum Role implements GrantedAuthority {

    USER,
    ADMIN;

    /**
     * Метод для получения роли пользователя
     * @return роль пользователя
     */
    @Override
    public String getAuthority() {
        return name();
    }
}
