package ru.pet.project.shulzhenko.online.store.api.gateway.service;

import reactor.core.publisher.Mono;

import java.time.Duration;

public interface RefreshTokenService {

    Mono<Void> save(String username, String refreshToken, Duration ttl);

    Mono<Boolean> isValid(String username, String refreshToken);

    Mono<Void> revoke(String username);
}