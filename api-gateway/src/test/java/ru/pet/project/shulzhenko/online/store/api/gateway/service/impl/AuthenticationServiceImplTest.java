package ru.pet.project.shulzhenko.online.store.api.gateway.service.impl;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.JwtAuthenticationDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.RefreshTokenDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserCredentialsRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.Role;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.User;
import ru.pet.project.shulzhenko.online.store.api.gateway.repository.UserRepository;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.JwtService;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.UserService;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit-тесты для {@link AuthenticationServiceImpl}.
 * <p>
 * Все внешние зависимости (репозиторий, JwtService, PasswordEncoder, UserService)
 * замоканы через Mockito — тестируется исключительно логика сервиса в изоляции.
 * Для реактивных потоков используется StepVerifier из reactor-test.
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    private User user;
    private UserCredentialsRequestDto credentialsDto;
    private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final String USERNAME = "john_doe";
    private static final String EMAIL = "test@example.com";
    private static final String RAW_PASSWORD = "rawPassword123";
    private static final String ENCODED_PASSWORD = "encodedPassword123";

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(USER_ID);
        user.setUsername(USERNAME);
        user.setPassword(ENCODED_PASSWORD);

        credentialsDto = new UserCredentialsRequestDto(USERNAME, RAW_PASSWORD);
    }

    // ---------------------------------------------------------------------
    // login()
    // ---------------------------------------------------------------------
    @Nested
    @DisplayName("login()")
    class LoginTests {

        @Test
        @DisplayName("Позитивный сценарий: корректные логин/пароль -> возвращается JWT токен")
        void login_ValidCredentials_ReturnsJwtToken() {
            JwtAuthenticationDto expectedToken = new JwtAuthenticationDto("access-token", "refresh-token");

            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
            when(jwtService.generateAuthToken(USERNAME)).thenReturn(Mono.just(expectedToken));

            StepVerifier.create(authenticationService.login(credentialsDto))
                    .expectNext(expectedToken)
                    .verifyComplete();

            verify(userRepository).findByUsername(USERNAME);
            verify(passwordEncoder).matches(RAW_PASSWORD, ENCODED_PASSWORD);
            verify(jwtService).generateAuthToken(USERNAME);
        }

        @Test
        @DisplayName("Негативный сценарий: пользователь не найден -> UserException")
        void login_UserNotFound_ThrowsUserException() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.empty());

            StepVerifier.create(authenticationService.login(credentialsDto))
                    .expectErrorMatches(throwable ->
                            throwable instanceof UserException
                            && ((UserException) throwable).getErrorType() == ErrorType.USERNAME_OR_PASSWORD_IS_NOT_CORRECT)
                    .verify();

            verify(jwtService, never()).generateAuthToken(any());
        }

        @Test
        @DisplayName("Негативный сценарий: неверный пароль -> UserException")
        void login_WrongPassword_ThrowsUserException() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.just(user));
            when(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).thenReturn(false);

            StepVerifier.create(authenticationService.login(credentialsDto))
                    .expectErrorMatches(throwable ->
                            throwable instanceof UserException
                            && ((UserException) throwable).getErrorType() == ErrorType.USERNAME_OR_PASSWORD_IS_NOT_CORRECT)
                    .verify();

            verify(jwtService, never()).generateAuthToken(any());
        }

        @Test
        @DisplayName("Негативный сценарий: репозиторий возвращает ошибку -> она пробрасывается дальше")
        void login_RepositoryError_PropagatesError() {
            RuntimeException dbError = new RuntimeException("DB connection failed");
            when(userRepository.findByUsername(USERNAME)).thenReturn(Mono.error(dbError));

            StepVerifier.create(authenticationService.login(credentialsDto))
                    .expectErrorMatches(throwable -> throwable == dbError)
                    .verify();

            verifyNoInteractions(passwordEncoder, jwtService);
        }
    }

    // ---------------------------------------------------------------------
    // register()
    // ---------------------------------------------------------------------
    @Nested
    @DisplayName("register()")
    class RegisterTests {

        @Test
        @DisplayName("Позитивный сценарий: успешная регистрация -> возвращается UserDtoResponse")
        void register_ValidData_ReturnsUserDto() {
            UserDtoResponse expectedResponse = new UserDtoResponse(USER_ID, USERNAME, EMAIL, Role.USER);
            when(userService.createUser(credentialsDto)).thenReturn(Mono.just(expectedResponse));

            StepVerifier.create(authenticationService.register(credentialsDto))
                    .expectNext(expectedResponse)
                    .verifyComplete();

            verify(userService).createUser(credentialsDto);
        }

        @Test
        @DisplayName("Негативный сценарий: пользователь уже существует -> ошибка пробрасывается")
        void register_UserAlreadyExists_PropagatesError() {
            UserException userExistsError = new UserException(ErrorType.USERNAME_ALREADY_EXISTS, USERNAME);
            when(userService.createUser(credentialsDto)).thenReturn(Mono.error(userExistsError));

            StepVerifier.create(authenticationService.register(credentialsDto))
                    .expectErrorMatches(throwable ->
                            throwable instanceof UserException
                            && ((UserException) throwable).getErrorType() == ErrorType.USERNAME_ALREADY_EXISTS)
                    .verify();
        }
    }

    // ---------------------------------------------------------------------
    // refreshToken()
    // ---------------------------------------------------------------------
    @Nested
    @DisplayName("refreshToken()")
    class RefreshTokenTests {

        @Test
        @DisplayName("Позитивный сценарий: валидный refresh-токен -> возвращается новая пара токенов")
        void refreshToken_ValidToken_ReturnsNewTokenPair() {
            RefreshTokenDto refreshTokenDto = new RefreshTokenDto("valid-refresh-token");
            Claims claims = mock(Claims.class);
            JwtAuthenticationDto newTokens = new JwtAuthenticationDto("new-access", "new-refresh");

            when(claims.getSubject()).thenReturn(USERNAME);
            when(jwtService.validateAndParseClaims("valid-refresh-token")).thenReturn(Mono.just(claims));
            when(jwtService.rotateRefreshToken(USERNAME)).thenReturn(Mono.just(newTokens));

            StepVerifier.create(authenticationService.refreshToken(refreshTokenDto))
                    .expectNext(newTokens)
                    .verifyComplete();

            verify(jwtService).validateAndParseClaims("valid-refresh-token");
            verify(jwtService).rotateRefreshToken(USERNAME);
        }

        @Test
        @DisplayName("Негативный сценарий: невалидный/просроченный токен -> ошибка пробрасывается")
        void refreshToken_InvalidToken_PropagatesError() {
            RefreshTokenDto refreshTokenDto = new RefreshTokenDto("expired-token");
            RuntimeException jwtError = new RuntimeException("Token expired");

            when(jwtService.validateAndParseClaims("expired-token")).thenReturn(Mono.error(jwtError));

            StepVerifier.create(authenticationService.refreshToken(refreshTokenDto))
                    .expectErrorMatches(throwable -> throwable == jwtError)
                    .verify();

            verify(jwtService, never()).rotateRefreshToken(any());
        }
    }

    // ---------------------------------------------------------------------
    // logout()
    // ---------------------------------------------------------------------
    @Nested
    @DisplayName("logout()")
    class LogoutTests {

        @Test
        @DisplayName("Позитивный сценарий: успешный отзыв refresh-токена")
        void logout_ValidUsername_CompletesSuccessfully() {
            when(jwtService.revokeRefreshToken(USERNAME)).thenReturn(Mono.empty());

            StepVerifier.create(authenticationService.logout(USERNAME))
                    .verifyComplete();

            verify(jwtService).revokeRefreshToken(USERNAME);
        }

        @Test
        @DisplayName("Негативный сценарий: ошибка при отзыве токена -> пробрасывается дальше")
        void logout_RevokeFails_PropagatesError() {
            RuntimeException revokeError = new RuntimeException("Redis unavailable");
            when(jwtService.revokeRefreshToken(USERNAME)).thenReturn(Mono.error(revokeError));

            StepVerifier.create(authenticationService.logout(USERNAME))
                    .expectErrorMatches(throwable -> throwable == revokeError)
                    .verify();
        }
    }
}