package ru.pet.project.shulzhenko.online.store.api.gateway.service;

import io.jsonwebtoken.Claims;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.JwtAuthenticationDto;
import ru.pet.project.shulzhenko.online.store.common.core.exception.CustomJwtException;

/**
 * Сервис для работы с JWT-токенами.
 */
public interface JwtService {

    /**
     * Генерирует JWT-токены (access и refresh) для указанного пользователя.
     *
     * @param username имя пользователя
     * @return DTO с access и refresh токенами
     */
    Mono<JwtAuthenticationDto> generateAuthToken(String username);

    /**
     * Обновляет access-токен на основе refresh-токена.
     *
     * @param refreshToken refresh-токен
     * @return DTO с новым access-токеном и старым refresh-токеном
     * @throws CustomJwtException если тип токена некорректен
     */
    Mono<JwtAuthenticationDto> rotateRefreshToken(String refreshToken);

    Mono<Void> revokeRefreshToken(String username);

    Mono<Claims> validateAndParseClaims(String token);
}