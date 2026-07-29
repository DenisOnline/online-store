package ru.pet.project.shulzhenko.online.store.api.gateway.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.JwtAuthenticationDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.JwtService;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.RefreshTokenService;
import ru.pet.project.shulzhenko.online.store.common.core.util.CustomClaims;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;
import ru.pet.project.shulzhenko.online.store.common.core.util.TokenType;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * Сервис для работы с JWT-токенами.
 *
 * <p>Предоставляет методы генерации access и refresh токенов,
 * проверки их валидности и извлечения имени пользователя из токена.</p>
 */
@Service
@Log4j2
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private final RefreshTokenService refreshTokenService;

    /**
     * Секретный ключ для подписи JWT.
     */
    @Value("${jwt.secret}")
    private String jwtSecret;

    /**
     * Время жизни access-токена в часах.
     */
    @Value("${jwt.access-ttl-hours}")
    private Duration accessTtlHours;

    /**
     * Время жизни refresh-токена в днях.
     */
    @Value("${jwt.refresh-ttl-days}")
    private Duration refreshTtlDays;

    /**
     * Генерирует пару JWT-токенов и сохраняет refresh-токен в Redis.
     *
     * @param username имя пользователя
     * @return JwtAuthenticationDto с access и refresh токенами
     */
    @Override
    public Mono<JwtAuthenticationDto> generateAuthToken(String username) {
        log.info(LogType.AUTH_TOKEN_GENERATE);
        return generateTokenPair(username)
                .flatMap(dto -> persistRefreshToken(username, dto));
    }

    /**
     * Обновляет access-токен на основе валидного refresh-токена.
     * Выполняет ротацию: старый refresh-токен инвалидируется, выдаётся новая пара.
     */
    @Override
    public Mono<JwtAuthenticationDto> rotateRefreshToken(String username) {
        return refreshTokenService.revoke(username)
                .then(generateTokenPair(username))
                .flatMap(newJwtToken -> refreshTokenService.save(
                                        username,
                                        newJwtToken.refreshToken(),
                                        refreshTtlDays
                                )
                                .thenReturn(newJwtToken)
                );
    }

    /**
     * Отзывает refresh-токен пользователя (logout).
     *
     * @param username имя пользователя
     */
    @Override
    public Mono<Void> revokeRefreshToken(String username) {
        return refreshTokenService.revoke(username).then();
    }

    /**
     * Валидирует JWT-токен и возвращает его содержимое.
     * @param token JWT-токен
     * @return Claims
     */
    @Override
    public Mono<Claims> validateAndParseClaims(String token) {
        return Mono.fromSupplier(() ->
                Jwts.parser()
                        .verifyWith(getSignInKey())
                        .build()
                        .parseSignedClaims(token)
                        .getPayload()
        );
    }

    /**
     * сохраняет refresh-токен в Redis.
     * @param username username пользователя
     * @param dto JwtAuthenticationDto
     * @return JwtAuthenticationDto
     */
    private Mono<JwtAuthenticationDto> persistRefreshToken(String username, JwtAuthenticationDto dto) {
        return refreshTokenService
                .save(username, dto.refreshToken(), refreshTtlDays)
                .thenReturn(dto);
    }

    /**
     * Генерирует пару JWT-токенов
     *
     * @param username
     * @return
     */
    private Mono<JwtAuthenticationDto> generateTokenPair(String username) {
        return Mono.fromCallable(() -> JwtAuthenticationDto.builder()
                        .accessToken(generateToken(username, accessTtlHours, TokenType.ACCESS))
                        .refreshToken(generateToken(username, refreshTtlDays, TokenType.REFRESH))
                        .build())
                .subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * Генерирует JWT-токен
     * @param username username пользователя
     * @param ttl время жизни токена
     * @param tokenType тип токена
     * @return JWT-токен
     */
    private String generateToken(String username, Duration ttl, TokenType tokenType) {
        Instant now = Instant.now();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(username)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .claim(CustomClaims.TYPE.getMessage(), tokenType.getMessage())
                .signWith(getSignInKey())
                .compact();
    }

    /**
     * Получает секретный ключ для подписи JWT.
     * @return SecretKey
     */
    private SecretKey getSignInKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }
}