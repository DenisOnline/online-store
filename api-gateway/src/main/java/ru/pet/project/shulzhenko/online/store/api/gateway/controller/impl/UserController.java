package ru.pet.project.shulzhenko.online.store.api.gateway.controller.impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.controller.UserApi;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserUpdateEmailRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.api.gateway.security.UserDetailsImpl;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.UserService;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;

import java.util.UUID;

/**
 * Контроллер для обработки пользовательски запросов.
 * <p>Обрабатывает запросы по пути <b>/api/users</b></p>
 */
@Log4j2
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController implements UserApi {

    private final UserService userService;

    /**
     * Запрос на получение информации о текущем пользователе.
     *
     * @param userDetails данные текущего пользователя
     * @return информация о текущем пользователе
     */
    @Override
    @GetMapping("/me")
    public Mono<ResponseEntity<UserDtoResponse>> me(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        log.debug(LogType.DEBUG_API_REQUEST.getMessage(), "GET: /api/users/me");
        return userService.me(userDetails)
                .map(ResponseEntity::ok)
                .doOnSuccess(__ -> log.debug(
                        LogType.DEBUG_API_RESPONSE.getMessage(),
                        "GET: /api/users/me"
                ));
    }

    /**
     * Запрос на получение списка всех пользователей.
     *
     * @return список всех пользователей
     */
    @Override
    @GetMapping("/all")
    public Flux<UserDtoResponse> findAllUsers() {
        log.debug(LogType.DEBUG_API_REQUEST.getMessage(), "GET: /api/users/all");
        return userService.findAllUsers()
                .doOnComplete(() -> log.debug(
                        LogType.DEBUG_API_RESPONSE.getMessage(),
                        "GET: /api/users/all"
                ));
    }

    /**
     * Запрос на получение пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя
     * @return информация о пользователе
     * @throws UserException если пользователь не найден
     */
    @Override
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Mono<ResponseEntity<UserDtoResponse>> findUserById(@PathVariable UUID id) {
        log.debug(LogType.DEBUG_API_REQUEST.getMessage(), "GET: /api/users/{id}", id);
        return userService.findUserById(id)
                .map(ResponseEntity::ok)
                .doOnSuccess(__ -> log.debug(
                        LogType.DEBUG_API_RESPONSE.getMessage(),
                        "GET: /api/users/{id}",
                        id
                ));
    }

    /**
     * Запрос на обновление email пользователя.
     *
     * @param id                   идентификатор пользователя
     * @param userUpdateEmailRequestDto новая информация о пользователе
     * @return новая информация о пользователе
     */
    @Override
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN') or @userServiceImpl.isAccountOwner(#id, authentication.name)")
    public Mono<ResponseEntity<UserDtoResponse>> updateEmailUserById(
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateEmailRequestDto userUpdateEmailRequestDto
    ) {
        log.debug(LogType.DEBUG_API_REQUEST.getMessage(), "PUT: /api/users/{id}", id);
        return userService.updateEmailUserById(id, userUpdateEmailRequestDto)
                .map(ResponseEntity::ok)
                .doOnSuccess(__ -> log.debug(LogType.DEBUG_API_RESPONSE.getMessage(), "PUT: /api/users/{id}", id));
    }

    /**
     * Запрос на удаление пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя
     * @return код ответа 204
     */
    @Override
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN') or @userServiceImpl.isAccountOwner(#id, authentication.name)")
    public Mono<ResponseEntity<Void>> deleteUserById(@PathVariable UUID id) {
        log.debug(LogType.DEBUG_API_REQUEST.getMessage(), "DEL: /api/users/{}", id);
        return userService.deleteUserById(id)
                .thenReturn(ResponseEntity.noContent().<Void>build())
                .doOnSuccess(__ -> log.debug(LogType.DEBUG_API_RESPONSE.getMessage(), "DEL: /api/users/{}", id));
    }
}