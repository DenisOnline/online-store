package ru.pet.project.shulzhenko.online.store.api.gateway.service.impl;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.JwtAuthenticationDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.RefreshTokenDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserCredentialsRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.User;
import ru.pet.project.shulzhenko.online.store.api.gateway.repository.UserRepository;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.AuthenticationService;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.JwtService;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.UserService;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;

/**
 * Сервис, отвечающий за аутентификацию и управление JWT-токенами.
 *
 * <p>
 * Реализует:
 * <ul>
 *     <li>вход пользователя в систему</li>
 *     <li>регистрацию пользователей</li>
 *     <li>обновление access-токена</li>
 *     <li>получение профиля текущего пользователя</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;

    /**
     * Вход пользователя в систему.
     * @param userCredentialsRequestDto учетные данные пользователя
     * @return JWT-токен
     */
    @Override
    public Mono<JwtAuthenticationDto> login(UserCredentialsRequestDto userCredentialsRequestDto)  {
        log.info(LogType.AUTH_LOGIN_ATTEMPT.getMessage(), userCredentialsRequestDto.username());
        return findByCredentials(userCredentialsRequestDto)
                .doOnNext(user ->
                        log.info(
                                LogType.AUTH_LOGIN_SUCCESS.getMessage(),
                                user.getId(),
                                user.getUsername()
                        )
                )
                .flatMap(user -> jwtService.generateAuthToken(user.getUsername()));
    }

    /**
     * Регистрация пользователя.
     * @param userCredentialsRequestDto данные для регистрации
     * @return DTO с данными пользователя
     */
    @Override
    public Mono<UserDtoResponse> register(UserCredentialsRequestDto userCredentialsRequestDto) {
        log.info(LogType.AUTH_REGISTER_ATTEMPT.getMessage(), userCredentialsRequestDto.username());
        return userService.createUser(userCredentialsRequestDto);
    }


    @Override
    public Mono<JwtAuthenticationDto> refreshToken(RefreshTokenDto token) {
        log.info(LogType.AUTH_TOKEN_REFRESH.getMessage());
        return jwtService.validateAndParseClaims(token.refreshToken())
                .map(Claims::getSubject)
                .flatMap(jwtService::rotateRefreshToken);
    }

    /**
     * Выход пользователя из системы — отзыв refresh-токена.
     *
     * @param username имя пользователя
     */
    @Override
    public Mono<Void> logout(String username) {
        return jwtService.revokeRefreshToken(username);
    }

    /**
     * Проверяет учетные данные пользователя: если username в базе есть, сравнивает пароль
     * из dto с тем, что пришёл из базы. Если пароли совпадают — возвращает пользователя.
     *
     * @param userCredentialsRequestDto DTO с логином и паролем
     * @return User энтити
     * @throws UserException если логин или пароль неверны
     */
    private Mono<User> findByCredentials(UserCredentialsRequestDto userCredentialsRequestDto) {
        return userRepository.findByUsername(userCredentialsRequestDto.username())
                .flatMap(user -> Mono.fromCallable(() ->
                                        passwordEncoder.matches(
                                                userCredentialsRequestDto.password(),
                                                user.getPassword()
                                        )
                                )
                        .subscribeOn(Schedulers.boundedElastic())
                        .flatMap(matches -> matches
                                ? Mono.just(user)
                                : Mono.error(new UserException(ErrorType.USERNAME_OR_PASSWORD_IS_NOT_CORRECT))
                        )
                )
                .switchIfEmpty(Mono.error(
                        new UserException(ErrorType.USERNAME_OR_PASSWORD_IS_NOT_CORRECT)
                ));
    }
}