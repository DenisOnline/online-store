package ru.pet.project.shulzhenko.online.store.api.gateway.service;

import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.JwtAuthenticationDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.RefreshTokenDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserCredentialsRequestDto;
import ru.pet.project.shulzhenko.online.store.common.core.exception.CustomJwtException;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;

/**
 * Сервис по работе с аутентификацией и регистрацией пользователей.
 */
public interface AuthenticationService {

    /**
     * Выполняет аутентификацию пользователя по имени и паролю.
     *
     * @param userCredentialsRequestDto учетные данные пользователя
     * @return JWT-токены аутентификации
     * @throws UserException если учетные данные некорректны
     */
    Mono<JwtAuthenticationDto> login(UserCredentialsRequestDto userCredentialsRequestDto) throws UserException;

    /**
     * Регистрирует нового пользователя в системе.
     *
     * @param userCredentialsRequestDto данные для регистрации
     * @return краткое представление зарегистрированного пользователя без пароля
     */
    Mono<UserDtoResponse> register(UserCredentialsRequestDto userCredentialsRequestDto);


    Mono<JwtAuthenticationDto> refreshToken(RefreshTokenDto token) throws CustomJwtException;


    Mono<Void> logout(String username);
}