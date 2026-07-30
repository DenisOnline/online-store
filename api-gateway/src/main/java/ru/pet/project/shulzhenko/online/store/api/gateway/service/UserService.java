package ru.pet.project.shulzhenko.online.store.api.gateway.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.security.UserDetailsImpl;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserUpdateEmailRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserCredentialsRequestDto;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.Role;

import java.util.UUID;

/**
 * Сервис для работы с пользователями.
 */
public interface UserService {

    /**
     * Создаёт нового пользователя на основе переданных учетных данных.
     * <p>
     * В рамках выполнения:
     * <ol>
     *     <li>Проверяется уникальность имени пользователя;</li>
     *     <li>Кодирование пароля;</li>
     *     <li>Пользователю назначается дефолтная роль {@link Role#USER};</li>
     *     <li>Пользователь сохраняется в базе данных.</li>
     * </ol>
     *
     * @param userCredentialsRequestDto данные для регистрации пользователя
     * @return краткое представление созданного пользователя без пароля
     * @throws UserException, если пользовать с этим username именем уже существует
     */
    Mono<UserDtoResponse> createUser(UserCredentialsRequestDto userCredentialsRequestDto) throws UserException;

    /**
     * Возвращает профиль текущего аутентифицированного пользователя.
     *
     * @param userDetails данные текущего пользователя
     * @return полное представление пользователя с его заказами без пароля
     * @throws UserException если пользователь не найден
     */
    Mono<UserDtoResponse> me(UserDetailsImpl userDetails);

    /**
     * Возвращает список всех пользователей.
     * @return страница пользователей
     */
    Flux<UserDtoResponse> findAllUsers();

    /**
     * Возвращает пользователя по его уникальному идентификатору.
     * @param id идентификатор пользователя
     * @return полное представление пользователя с его заказами без пароля
     * @throws UserException если пользователь с переданным идентификатором не найден
     */
    Mono<UserDtoResponse> findUserById(UUID id) throws UserException;

    /**
     * Обновляет пользователя по его UUID.
     * @param id UUID пользователя
     * @param userUpdateEmailRequestDto данные для обновления
     * @return dto с обновленными данными пользователя
     * @throws UserException если пользователь с переданным идентификатором не найден
     */
    Mono<UserDtoResponse> updateEmailUserById(UUID id, UserUpdateEmailRequestDto userUpdateEmailRequestDto) throws UserException;

    /**
     * Удаляет пользователя по его уникальному идентификатору.
     *
     * @param id идентификатор пользователя
     * @throws UserException если пользователь с переданным идентификатором не найден
     */
    Mono<Void> deleteUserById(UUID id) throws UserException;

    /**
     * Проверяет, является ли пользователь владельцем аккаунта.
     * @param id UUID пользователя
     * @return true, если пользователь является владельцем аккаунта, иначе false
     * @throws UserException если пользователь с переданным идентификатором не найден
     */
    Mono<Boolean> isAccountOwner(UUID id, String username) throws UserException;
}