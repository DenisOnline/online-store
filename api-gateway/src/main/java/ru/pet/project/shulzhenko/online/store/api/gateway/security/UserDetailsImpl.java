package ru.pet.project.shulzhenko.online.store.api.gateway.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.User;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

/**
 * Детали пользователя для Spring Security.
 *
 * <p>Реализует интерфейс {@link UserDetails} для использования в контексте безопасности.
 * Оборачивает сущность {@link User} и предоставляет информацию о правах доступа и учетных данных.</p>
 *
 * @param user объект пользователя
 */
public record UserDetailsImpl(User user) implements UserDetails {

    /**
     * Получает идентификатор пользователя.
     * @return идентификатор пользователя
     */
    public UUID getUserId() {
        return user.getId();
    }

    /**
     * Получает username пользователя.
     * @return username пользователя
     */
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    /**
     * Получает пароль пользователя.
     * @return пароль пользователя
     */
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     * Получает роли пользователя.
     * @return Коллекция ролей пользователя
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(user.getRole());
    }

    /**
     * Проверяет, активен ли аккаунт пользователя.
     * @return true, если аккаунт активен, иначе false
     */
    @Override
    public boolean isAccountNonExpired() { return true; }

    /**
     * Проверяет, заблокирован ли аккаунт пользователя.
     * @return true, если аккаунт заблокирован, иначе false
     */
    @Override
    public boolean isAccountNonLocked() { return true; }

    /**
     * Проверяет, не истек ли срок действия учетных данных пользователя.
     * @return true, если учетные данные не истекли, иначе false
     */
    @Override
    public boolean isCredentialsNonExpired() { return true; }

    /**
     * Проверяет, включен ли аккаунт пользователя.
     * @return true, если аккаунт включен, иначе false.
     */
    @Override
    public boolean isEnabled() { return true; }
}