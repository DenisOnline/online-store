package ru.pet.project.shulzhenko.online.store.api.gateway.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.RefreshToken;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.User;
import ru.pet.project.shulzhenko.online.store.api.gateway.repository.RefreshTokenRepository;
import ru.pet.project.shulzhenko.online.store.api.gateway.repository.UserRepository;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link RefreshTokenServiceImpl}.
 *
 * <p><b>Предположения о неизвестных сигнатурах</b> (поправьте, если отличаются):
 * <ul>
 *     <li>{@code refreshTokenRepository.upsert(...)} -> {@code Mono<Integer>} (rowsModified)</li>
 *     <li>{@code refreshTokenRepository.deleteByUserId(...)} -> {@code Mono<Void>}</li>
 *     <li>{@code refreshTokenRepository.findById(...)} -> {@code Mono<RefreshToken>}</li>
 *     <li>{@code User.getId()} -> {@code UUID}</li>
 *     <li>{@code RefreshToken} имеет конструктор {@code (UUID userId, String refreshToken, Instant expiresAt, Instant createdAt)}
 *     и геттеры {@code getUserId()/getRefreshToken()/getExpiresAt()}</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RefreshTokenServiceImpl — unit тесты")
class RefreshTokenServiceImplTest {

    private static final String KEY_PREFIX = "refresh_token:";
    private static final String USERNAME = "john_doe";
    private static final String REFRESH_TOKEN = "refresh-token-value";
    private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReactiveRedisTemplate<String, RefreshToken> refreshTokenRedisTemplate;

    @Mock
    private ReactiveValueOperations<String, RefreshToken> valueOperations;

    @InjectMocks
    private RefreshTokenServiceImpl refreshTokenService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(USER_ID)
                .username(USERNAME)
                .build();
        lenient().when(refreshTokenRedisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Nested
    @DisplayName("save()")
    class SaveTests {

        @Test
        @DisplayName("позитивный: пользователь найден -> запись в БД и кэш успешна")
        void save_shouldPersistToDbAndCache_whenUserExists() {
            Duration ttl = Duration.ofDays(7);

            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(refreshTokenRepository.upsert(eq(USER_ID), eq(REFRESH_TOKEN), any(Instant.class), any(Instant.class)))
                    .thenReturn(Mono.just(1));
            when(valueOperations.set(eq(KEY_PREFIX + USERNAME), any(RefreshToken.class), eq(ttl)))
                    .thenReturn(Mono.just(true));

            StepVerifier.create(refreshTokenService.save(USERNAME, REFRESH_TOKEN, ttl))
                    .verifyComplete();

            verify(userRepository).findByUsername(USERNAME);
            verify(refreshTokenRepository).upsert(eq(USER_ID), eq(REFRESH_TOKEN), any(Instant.class), any(Instant.class));
            verify(valueOperations).set(eq(KEY_PREFIX + USERNAME), any(RefreshToken.class), eq(ttl));
        }

        @Test
        @DisplayName("негативный: пользователь не найден -> NOT_FOUND_USERNAME, БД/кэш не трогаем")
        void save_shouldFail_whenUserNotFound() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.empty());

            StepVerifier.create(refreshTokenService.save(USERNAME, REFRESH_TOKEN, Duration.ofDays(7)))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.NOT_FOUND_USERNAME)
                    .verify();

            verify(refreshTokenRepository, never()).upsert(any(), anyString(), any(), any());
            verify(valueOperations, never()).set(anyString(), any(), any());
        }

        @Test
        @DisplayName("негативный: upsert не затронул строк (rowsModified=0) -> JWT_HAS_ALREADY_BEEN_UPDATED")
        void save_shouldFail_whenUpsertModifiesNoRows() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(refreshTokenRepository.upsert(eq(USER_ID), eq(REFRESH_TOKEN), any(Instant.class), any(Instant.class)))
                    .thenReturn(Mono.just(0));

            StepVerifier.create(refreshTokenService.save(USERNAME, REFRESH_TOKEN, Duration.ofDays(7)))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.JWT_HAS_ALREADY_BEEN_UPDATED)
                    .verify();

            verify(valueOperations, never()).set(anyString(), any(), any());
        }

        @Test
        @DisplayName("негативный: ошибка записи в Redis пробрасывается наверх")
        void save_shouldPropagateError_whenRedisSetFails() {
            Duration ttl = Duration.ofDays(7);

            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(refreshTokenRepository.upsert(eq(USER_ID), eq(REFRESH_TOKEN), any(Instant.class), any(Instant.class)))
                    .thenReturn(Mono.just(1));
            when(valueOperations.set(eq(KEY_PREFIX + USERNAME), any(RefreshToken.class), eq(ttl)))
                    .thenReturn(Mono.error(new RuntimeException("redis is down")));

            StepVerifier.create(refreshTokenService.save(USERNAME, REFRESH_TOKEN, ttl))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("redis is down"))
                    .verify();
        }
    }

    @Nested
    @DisplayName("isValid()")
    class IsValidTests {

        @Test
        @DisplayName("позитивный: валидный токен есть в кэше -> true, БД реально не запрашивается")
        void isValid_shouldReturnTrue_whenCacheHasMatchingNonExpiredToken() {
            RefreshToken cached = new RefreshToken(USER_ID, REFRESH_TOKEN, Instant.now().plus(Duration.ofDays(1)), Instant.now());
            when(valueOperations.get(KEY_PREFIX + USERNAME)).thenReturn(Mono.just(cached));

            StepVerifier.create(refreshTokenService.isValid(USERNAME, REFRESH_TOKEN))
                    .expectNext(true)
                    .verifyComplete();

            verify(userRepository, never()).findByUsername(anyString());
            verify(refreshTokenRepository, never()).findById((UUID) any());
        }

        @Test
        @DisplayName("позитивный: токен в кэше не совпадает -> фолбэк в БД, там валиден -> true, кэш обновляется")
        void isValid_shouldFallBackToDb_whenCachedTokenDoesNotMatch() {
            RefreshToken staleCached = new RefreshToken(USER_ID, "old-token", Instant.now().plus(Duration.ofDays(1)), Instant.now());
            RefreshToken dbToken = new RefreshToken(USER_ID, REFRESH_TOKEN, Instant.now().plus(Duration.ofDays(1)), Instant.now());

            when(valueOperations.get(KEY_PREFIX + USERNAME)).thenReturn(Mono.just(staleCached));
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(refreshTokenRepository.findById(USER_ID)).thenReturn(Mono.just(dbToken));
            when(valueOperations.set(eq(KEY_PREFIX + USERNAME), eq(dbToken), any(Duration.class)))
                    .thenReturn(Mono.just(true));

            StepVerifier.create(refreshTokenService.isValid(USERNAME, REFRESH_TOKEN))
                    .expectNext(true)
                    .verifyComplete();

            verify(valueOperations).set(eq(KEY_PREFIX + USERNAME), eq(dbToken), any(Duration.class));
        }

        @Test
        @DisplayName("позитивный: токен в кэше просрочен -> фолбэк в БД, там валиден -> true")
        void isValid_shouldFallBackToDb_whenCachedTokenIsExpired() {
            RefreshToken expiredCached = new RefreshToken(USER_ID, REFRESH_TOKEN, Instant.now().minus(Duration.ofMinutes(1)), Instant.now());
            RefreshToken dbToken = new RefreshToken(USER_ID, REFRESH_TOKEN, Instant.now().plus(Duration.ofDays(1)), Instant.now());

            when(valueOperations.get(KEY_PREFIX + USERNAME)).thenReturn(Mono.just(expiredCached));
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(refreshTokenRepository.findById(USER_ID)).thenReturn(Mono.just(dbToken));
            when(valueOperations.set(eq(KEY_PREFIX + USERNAME), eq(dbToken), any(Duration.class)))
                    .thenReturn(Mono.just(true));

            StepVerifier.create(refreshTokenService.isValid(USERNAME, REFRESH_TOKEN))
                    .expectNext(true)
                    .verifyComplete();
        }

        @Test
        @DisplayName("позитивный: в кэше пусто -> фолбэк в БД, там валиден -> true, кэш прогревается")
        void isValid_shouldFallBackToDb_whenCacheIsEmpty() {
            RefreshToken dbToken = new RefreshToken(USER_ID, REFRESH_TOKEN, Instant.now().plus(Duration.ofDays(1)), Instant.now());

            when(valueOperations.get(KEY_PREFIX + USERNAME)).thenReturn(Mono.empty());
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(refreshTokenRepository.findById(USER_ID)).thenReturn(Mono.just(dbToken));
            when(valueOperations.set(eq(KEY_PREFIX + USERNAME), eq(dbToken), any(Duration.class)))
                    .thenReturn(Mono.just(true));

            StepVerifier.create(refreshTokenService.isValid(USERNAME, REFRESH_TOKEN))
                    .expectNext(true)
                    .verifyComplete();
        }

        @Test
        @DisplayName("негативный: кэш пуст, в БД токена нет вовсе -> false")
        void isValid_shouldReturnFalse_whenNoTokenInCacheOrDb() {
            when(valueOperations.get(KEY_PREFIX + USERNAME)).thenReturn(Mono.empty());
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(refreshTokenRepository.findById(USER_ID)).thenReturn(Mono.empty());

            StepVerifier.create(refreshTokenService.isValid(USERNAME, REFRESH_TOKEN))
                    .expectNext(false)
                    .verifyComplete();

            verify(valueOperations, never()).set(anyString(), any(), any());
        }

        @Test
        @DisplayName("негативный: кэш пуст, токен в БД не совпадает -> false, кэш не обновляется")
        void isValid_shouldReturnFalse_whenDbTokenDoesNotMatch() {
            RefreshToken dbToken = new RefreshToken(USER_ID, "another-token", Instant.now().plus(Duration.ofDays(1)), Instant.now());

            when(valueOperations.get(KEY_PREFIX + USERNAME)).thenReturn(Mono.empty());
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(refreshTokenRepository.findById(USER_ID)).thenReturn(Mono.just(dbToken));

            StepVerifier.create(refreshTokenService.isValid(USERNAME, REFRESH_TOKEN))
                    .expectNext(false)
                    .verifyComplete();

            verify(valueOperations, never()).set(anyString(), any(), any());
        }

        @Test
        @DisplayName("негативный: пользователь не найден при фолбэке в БД -> NOT_FOUND_USERNAME")
        void isValid_shouldFail_whenUserNotFoundDuringDbFallback() {
            when(valueOperations.get(KEY_PREFIX + USERNAME)).thenReturn(Mono.empty());
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.empty());

            StepVerifier.create(refreshTokenService.isValid(USERNAME, REFRESH_TOKEN))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.NOT_FOUND_USERNAME)
                    .verify();
        }
    }

    @Nested
    @DisplayName("revoke()")
    class RevokeTests {

        @Test
        @DisplayName("позитивный: пользователь найден -> удаление из БД и кэша выполняется")
        void revoke_shouldDeleteFromDbAndCache_whenUserExists() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(refreshTokenRepository.deleteByUserId(USER_ID)).thenReturn(Mono.empty());
            when(refreshTokenRedisTemplate.delete(KEY_PREFIX + USERNAME)).thenReturn(Mono.just(1L));

            StepVerifier.create(refreshTokenService.revoke(USERNAME))
                    .verifyComplete();

            verify(refreshTokenRepository).deleteByUserId(USER_ID);
            verify(refreshTokenRedisTemplate).delete(KEY_PREFIX + USERNAME);
        }

        @Test
        @DisplayName("негативный: пользователь не найден -> NOT_FOUND_USERNAME, удаление не выполняется")
        void revoke_shouldFail_whenUserNotFound() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.empty());

            StepVerifier.create(refreshTokenService.revoke(USERNAME))
                    .expectErrorMatches(ex -> ex instanceof UserException
                                              && ((UserException) ex).getErrorType() == ErrorType.NOT_FOUND_USERNAME)
                    .verify();

            verify(refreshTokenRepository, never()).deleteByUserId(any());
            verify(refreshTokenRedisTemplate, never()).delete(anyString());
        }

        @Test
        @DisplayName("негативный: ошибка удаления из БД пробрасывается наверх")
        void revoke_shouldPropagateError_whenDbDeleteFails() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(refreshTokenRepository.deleteByUserId(USER_ID))
                    .thenReturn(Mono.error(new RuntimeException("db connection lost")));
            lenient().when(refreshTokenRedisTemplate.delete(KEY_PREFIX + USERNAME)).thenReturn(Mono.just(1L));

            StepVerifier.create(refreshTokenService.revoke(USERNAME))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("db connection lost"))
                    .verify();
        }
    }
}