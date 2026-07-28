package ru.pet.project.shulzhenko.online.store.api.gateway.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.controller.annotation.*;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserUpdateEmailRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.api.gateway.security.UserDetailsImpl;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;

import java.util.UUID;

/**
 * Интерфейс для обработки пользовательски запросов.
 * <p>Обрабатывает запросы по пути <b>/api/users</b></p>
 */
public interface UserApi {

    /**
     * Запрос на получение информации о текущем пользователе.
     * @param userDetails данные текущего пользователя
     * @return информация о текущем пользователе
     */
    @ApiDocumentationMe
    Mono<ResponseEntity<UserDtoResponse>> me(@AuthenticationPrincipal UserDetailsImpl userDetails);

    /**
     * Запрос на получение списка всех пользователей.
     *
     * @return список всех пользователей
     */
    @ApiDocumentationFindAllUsers
    Flux<UserDtoResponse> findAllUsers();

    /**
     * Запрос на получение пользователя по его идентификатору.
     * @param id идентификатор пользователя
     * @return информация о пользователе
     * @throws UserException если пользователь не найден
     */
    @ApiDocumentationFindUserById
    Mono<ResponseEntity<UserDtoResponse>> findUserById(@PathVariable UUID id) throws UserException;

    /**
     * Запрос на обновление информации о пользователе.
     * @param id идентификатор пользователя
     * @param userUpdateEmailRequestDto новая информация о пользователе
     * @return новая информация о пользователе
     */
    @ApiDocumentationUpdateUserById
    Mono<ResponseEntity<UserDtoResponse>> updateEmailUserById(
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateEmailRequestDto userUpdateEmailRequestDto
    );

    /**
     * Запрос на удаление пользователя по его идентификатору.
     * @param id идентификатор пользователя
     * @return код ответа 204
     */
    @ApiDocumentationDeleteUserById
    Mono<ResponseEntity<Void>> deleteUserById(@PathVariable UUID id);
}