package ru.pet.project.shulzhenko.online.store.api.gateway.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.RefreshToken;
import ru.pet.project.shulzhenko.online.store.api.gateway.repository.RefreshTokenRepository;
import ru.pet.project.shulzhenko.online.store.api.gateway.repository.UserRepository;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.RefreshTokenService;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final String KEY_PREFIX = "refresh_token:";

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final ReactiveRedisTemplate<String, RefreshToken> refreshTokenRedisTemplate;

    @Override
    public Mono<Void> save(String username, String refreshToken, Duration ttl) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(ttl);
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UserException(ErrorType.NOT_FOUND_USERNAME, username)))
                .map(user -> new RefreshToken(user.getId(), refreshToken, expiresAt, now))
                .flatMap(tokenEntity -> refreshTokenRepository.upsert(
                                        tokenEntity.getUserId(),
                                        tokenEntity.getRefreshToken(),
                                        expiresAt,
                                        now
                                )
                                .filter(rowsModified -> rowsModified > 0)
                                .switchIfEmpty(Mono.error(new UserException(ErrorType.JWT_HAS_ALREADY_BEEN_UPDATED, username)))
                                .thenReturn(tokenEntity)
                )
                .flatMap(tokenEntity -> refreshTokenRedisTemplate.opsForValue().set(
                        KEY_PREFIX + username, tokenEntity, ttl
                ))
                .then();
    }

    @Override
    public Mono<Boolean> isValid(String username, String refreshToken) {
        return refreshTokenRedisTemplate.opsForValue()
                .get(KEY_PREFIX + username)
                .flatMap(tokenEntityCache ->
                        isValidToken(tokenEntityCache, refreshToken)
                                ? Mono.just(true)
                                : isRefreshTokenValidFromBD(username, refreshToken)
                )
                .switchIfEmpty(Mono.defer(() -> isRefreshTokenValidFromBD(username, refreshToken)));
    }

    @Override
    public Mono<Void> revoke(String username) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UserException(ErrorType.NOT_FOUND_USERNAME, username)))
                .flatMap(user -> Mono.when(
                        refreshTokenRepository.deleteByUserId(user.getId()),
                        refreshTokenRedisTemplate.delete(KEY_PREFIX + username)
                ));
    }

    private Mono<Boolean> isRefreshTokenValidFromBD(String username, String refreshToken) {
        return userRepository.findByUsername(username)
                .switchIfEmpty(Mono.error(new UserException(ErrorType.NOT_FOUND_USERNAME, username)))
                .flatMap(user -> refreshTokenRepository.findById(user.getId()))
                .flatMap(tokenEntityDB -> {
                    if (!isValidToken(tokenEntityDB, refreshToken)) {
                        return Mono.just(false);
                    }
                    Duration ttl = Duration.between(Instant.now(), tokenEntityDB.getExpiresAt());
                    return refreshTokenRedisTemplate.opsForValue()
                            .set(KEY_PREFIX + username, tokenEntityDB, ttl)
                            .thenReturn(true);
                })
                .defaultIfEmpty(false);
    }

    private boolean isValidToken(RefreshToken refreshTokenEntity, String refreshToken) {
        return refreshTokenEntity.getRefreshToken().equals(refreshToken)
               && refreshTokenEntity.getExpiresAt().isAfter(Instant.now());
    }
}