package ru.pet.project.shulzhenko.online.store.api.gateway.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.controller.annotation.ApiDocumentationLogin;
import ru.pet.project.shulzhenko.online.store.api.gateway.controller.annotation.ApiDocumentationRefresh;
import ru.pet.project.shulzhenko.online.store.api.gateway.controller.annotation.ApiDocumentationRegister;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.JwtAuthenticationDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.RefreshTokenDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserCredentialsRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;

/**
 * Интерфейс для работы с аутентификации и авторизации пользователей.
 * <p>Обрабатывает запросы по пути <b>/api/auth</b></p>
 */
public interface AuthenticationApi {

    /**
     * Запрос на регистрацию нового пользователя.
     * @param userCredentialsDto данные для регистрации
     * @return данные пользователя
     */
    @ApiDocumentationRegister
    Mono<UserDtoResponse> register(@Valid @RequestBody UserCredentialsRequestDto userCredentialsDto);

    /**
     * Запрос на аутентификацию пользователя.
     * @param userCredentialsDto данные для аутентификации
     * @return JWT токен
     */
    @ApiDocumentationLogin
    Mono<JwtAuthenticationDto> login(@Valid @RequestBody UserCredentialsRequestDto userCredentialsDto);

    /**
     * Запрос на обновление JWT токена.
     * @param refreshTokenDto данные для обновления
     * @return JWT токен
     */
    @ApiDocumentationRefresh
    Mono<JwtAuthenticationDto> refresh(@Valid @RequestBody RefreshTokenDto refreshTokenDto);

    Mono<Void> logout(@AuthenticationPrincipal UserDetails userDetails);
}
