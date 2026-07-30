package ru.pet.project.shulzhenko.online.store.api.gateway.entity;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Сущность пользователя.
 *
 * <p>Отображается в таблице "users". Хранит учетные данные пользователя, его роль
 * , почту и пароль в зашифрованном виде.</p>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table("users")
@Builder
public class User {

    /**
     * Идентификатор пользователя
     */
    @Id
    private UUID id;

    /**
     * Имя пользователя
     */
    @Column("username")
    private String username;

    /**
     * Пароль пользовател
     */
    @Column("password")
    private String password;

    /**
     * Почта пользователя
     */
    @Column("email")
    private String email;

    /**
     * Роль пользователя
     */
    @Column("role")
    private Role role;

    /**
     * Дата создания пользователя
     */
    @CreatedDate
    @Column("created_at")
    private Instant createdAt;

    /**
     * Дата обновления пользователя
     */
    @LastModifiedDate
    @Column("updated_at")
    private Instant updatedAt;

    /**
     * Версионирование для оптимистической блокировки
     */
    @Version
    @Column("version")
    private Long version;
}