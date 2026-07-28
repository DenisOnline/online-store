package ru.pet.project.shulzhenko.online.store.api.gateway.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Репозиторий для работы с сущностью {@link User}.
 */
@Repository
public interface UserRepository extends ReactiveCrudRepository<User, UUID> {

    /**
     * Находит пользователя по имени.
     *
     * @param username имя пользователя
     * @return {@link Optional} с пользователем или пустой, если пользователь не найден
     */
    Mono<User> findByUsername(String username);

    /**
     * Проверяет, существует ли пользователь с указанным именем.
     *
     * @param username имя пользователя
     * @return {@code true}, если пользователь существует, иначе {@code false}
     */
    Mono<Boolean> existsByUsername(String username);

    /**
     * Поиск пользователя по id
     * @param id id пользователя
     * @return {@link User}
     */
    Mono<User> findById(UUID id);
}