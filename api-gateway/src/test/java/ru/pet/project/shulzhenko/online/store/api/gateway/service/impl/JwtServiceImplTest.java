package ru.pet.project.shulzhenko.online.store.api.gateway.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.RefreshTokenService;
import ru.pet.project.shulzhenko.online.store.common.core.util.CustomClaims;
import ru.pet.project.shulzhenko.online.store.common.core.util.TokenType;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link JwtServiceImpl}.
 *
 * <p><b>Важно:</b> точная сигнатура {@link RefreshTokenService#save} и
 * {@link RefreshTokenService#revoke} у меня не видна из тестируемого класса —
 * я предположил {@code Mono<Boolean>}, т.к. фактический emitted-тип неважен
 * (сервис его игнорирует, используя {@code .then()}/{@code .thenReturn()}).
 * Если у вас другой возвращаемый тип — поправьте generic-параметр в моках.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JwtServiceImpl — unit тесты")
class JwtServiceImplTest {

    private static final String USERNAME = "john_doe";

    @Mock
    private RefreshTokenService refreshTokenService;

    private JwtServiceImpl jwtService;

    private String rawSecret;
    private SecretKey signInKey;
    private Duration accessTtl;
    private Duration refreshTtl;

    @BeforeEach
    void setUp() {
        jwtService = new JwtServiceImpl(refreshTokenService);

        // @Value-поля не инжектятся конструктором -> проставляем вручную через рефлексию
        byte[] keyBytes = new byte[64];
        new SecureRandom().nextBytes(keyBytes);
        rawSecret = Base64.getEncoder().encodeToString(keyBytes);
        signInKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(rawSecret));

        accessTtl = Duration.ofHours(1);
        refreshTtl = Duration.ofDays(7);

        ReflectionTestUtils.setField(jwtService, "jwtSecret", rawSecret);
        ReflectionTestUtils.setField(jwtService, "accessTtlHours", accessTtl);
        ReflectionTestUtils.setField(jwtService, "refreshTtlDays", refreshTtl);
    }

    private Claims parseWithTestKey(String token) {
        return Jwts.parser()
                .verifyWith(signInKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @Nested
    @DisplayName("generateAuthToken()")
    class GenerateAuthTokenTests {

        @Test
        @DisplayName("позитивный: генерирует access/refresh токены и сохраняет refresh в хранилище")
        void generateAuthToken_shouldReturnTokenPair_andPersistRefreshToken() {
            when(refreshTokenService.save(eq(USERNAME), anyString(), eq(refreshTtl)))
                    .thenReturn(Mono.empty());

            StepVerifier.create(jwtService.generateAuthToken(USERNAME))
                    .assertNext(dto -> {
                        assertThat(dto.accessToken()).isNotBlank();
                        assertThat(dto.refreshToken()).isNotBlank();
                        assertThat(dto.accessToken()).isNotEqualTo(dto.refreshToken());

                        Claims accessClaims = parseWithTestKey(dto.accessToken());
                        assertThat(accessClaims.getSubject()).isEqualTo(USERNAME);
                        assertThat(accessClaims.get(CustomClaims.TYPE.getMessage(), String.class))
                                .isEqualTo(TokenType.ACCESS.getMessage());

                        Claims refreshClaims = parseWithTestKey(dto.refreshToken());
                        assertThat(refreshClaims.getSubject()).isEqualTo(USERNAME);
                        assertThat(refreshClaims.get(CustomClaims.TYPE.getMessage(), String.class))
                                .isEqualTo(TokenType.REFRESH.getMessage());
                    })
                    .verifyComplete();

            verify(refreshTokenService).save(eq(USERNAME), anyString(), eq(refreshTtl));
        }

        @Test
        @DisplayName("негативный: ошибка сохранения refresh-токена пробрасывается наверх")
        void generateAuthToken_shouldPropagateError_whenPersistFails() {
            when(refreshTokenService.save(eq(USERNAME), anyString(), eq(refreshTtl)))
                    .thenReturn(Mono.error(new RuntimeException("redis is down")));

            StepVerifier.create(jwtService.generateAuthToken(USERNAME))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("redis is down"))
                    .verify();
        }
    }

    @Nested
    @DisplayName("rotateRefreshToken()")
    class RotateRefreshTokenTests {

        @Test
        @DisplayName("позитивный: старый токен отзывается, затем генерируется и сохраняется новый")
        void rotateRefreshToken_shouldRevokeOld_thenPersistNewToken() {
            when(refreshTokenService.revoke(USERNAME)).thenReturn(Mono.empty());
            when(refreshTokenService.save(eq(USERNAME), anyString(), eq(refreshTtl)))
                    .thenReturn(Mono.empty());

            StepVerifier.create(jwtService.rotateRefreshToken(USERNAME))
                    .assertNext(dto -> {
                        assertThat(dto.accessToken()).isNotBlank();
                        assertThat(dto.refreshToken()).isNotBlank();
                    })
                    .verifyComplete();

            InOrder inOrder = inOrder(refreshTokenService);
            inOrder.verify(refreshTokenService).revoke(USERNAME);
            inOrder.verify(refreshTokenService).save(eq(USERNAME), anyString(), eq(refreshTtl));
        }

        @Test
        @DisplayName("негативный: ошибка отзыва старого токена -> новый токен не генерируется")
        void rotateRefreshToken_shouldPropagateError_andSkipGeneration_whenRevokeFails() {
            when(refreshTokenService.revoke(USERNAME))
                    .thenReturn(Mono.error(new RuntimeException("revoke failed")));

            StepVerifier.create(jwtService.rotateRefreshToken(USERNAME))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("revoke failed"))
                    .verify();

            verify(refreshTokenService, never()).save(any(), any(), any());
        }
    }

    @Nested
    @DisplayName("revokeRefreshToken()")
    class RevokeRefreshTokenTests {

        @Test
        @DisplayName("позитивный: успешный отзыв завершается без ошибок")
        void revokeRefreshToken_shouldComplete_whenRevokeSucceeds() {
            when(refreshTokenService.revoke(USERNAME)).thenReturn(Mono.empty());

            StepVerifier.create(jwtService.revokeRefreshToken(USERNAME))
                    .verifyComplete();

            verify(refreshTokenService).revoke(USERNAME);
        }

        @Test
        @DisplayName("негативный: ошибка отзыва пробрасывается наверх")
        void revokeRefreshToken_shouldPropagateError_whenRevokeFails() {
            when(refreshTokenService.revoke(USERNAME))
                    .thenReturn(Mono.error(new RuntimeException("redis timeout")));

            StepVerifier.create(jwtService.revokeRefreshToken(USERNAME))
                    .expectErrorMatches(ex -> ex instanceof RuntimeException
                                              && ex.getMessage().equals("redis timeout"))
                    .verify();
        }
    }

    @Nested
    @DisplayName("validateAndParseClaims()")
    class ValidateAndParseClaimsTests {

        @Test
        @DisplayName("позитивный: валидный токен -> корректные claims")
        void validateAndParseClaims_shouldReturnClaims_whenTokenIsValid() {
            String token = Jwts.builder()
                    .subject("alice")
                    .issuedAt(Date.from(Instant.now()))
                    .expiration(Date.from(Instant.now().plus(Duration.ofHours(1))))
                    .claim(CustomClaims.TYPE.getMessage(), TokenType.REFRESH.getMessage())
                    .signWith(signInKey)
                    .compact();

            StepVerifier.create(jwtService.validateAndParseClaims(token))
                    .assertNext(claims -> {
                        assertThat(claims.getSubject()).isEqualTo("alice");
                        assertThat(claims.get(CustomClaims.TYPE.getMessage(), String.class))
                                .isEqualTo(TokenType.REFRESH.getMessage());
                    })
                    .verifyComplete();
        }

        @Test
        @DisplayName("негативный: просроченный токен -> ExpiredJwtException")
        void validateAndParseClaims_shouldFail_whenTokenIsExpired() {
            String expiredToken = Jwts.builder()
                    .subject("alice")
                    .issuedAt(Date.from(Instant.now().minus(Duration.ofHours(2))))
                    .expiration(Date.from(Instant.now().minus(Duration.ofHours(1))))
                    .signWith(signInKey)
                    .compact();

            StepVerifier.create(jwtService.validateAndParseClaims(expiredToken))
                    .expectError(ExpiredJwtException.class)
                    .verify();
        }

        @Test
        @DisplayName("негативный: токен подписан другим ключом -> SignatureException")
        void validateAndParseClaims_shouldFail_whenSignedWithDifferentKey() {
            SecretKey otherKey = Keys.hmacShaKeyFor(
                    Decoders.BASE64.decode(Base64.getEncoder().encodeToString(new byte[64]))
            );
            String tokenSignedWithOtherKey = Jwts.builder()
                    .subject("alice")
                    .issuedAt(Date.from(Instant.now()))
                    .expiration(Date.from(Instant.now().plus(Duration.ofHours(1))))
                    .signWith(otherKey)
                    .compact();

            StepVerifier.create(jwtService.validateAndParseClaims(tokenSignedWithOtherKey))
                    .expectError(SignatureException.class)
                    .verify();
        }

        @Test
        @DisplayName("негативный: некорректно сформированный токен -> JwtException")
        void validateAndParseClaims_shouldFail_whenTokenIsMalformed() {
            StepVerifier.create(jwtService.validateAndParseClaims("this-is-not-a-jwt"))
                    .expectError(JwtException.class)
                    .verify();
        }
    }
}