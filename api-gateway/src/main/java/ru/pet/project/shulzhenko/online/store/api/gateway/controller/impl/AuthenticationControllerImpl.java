package ru.pet.project.shulzhenko.online.store.api.gateway.controller.impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.api.gateway.controller.AuthenticationApi;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.JwtAuthenticationDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.RefreshTokenDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserCredentialsRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.api.gateway.service.AuthenticationService;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;

/**
 * Контроллер аутентификации и авторизации пользователей.
 * <p>Обрабатывает запросы по пути <b>/api/auth</b></p>
 */
@Log4j2
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthenticationControllerImpl implements AuthenticationApi {

    private final AuthenticationService authenticationService;

    /**
     * Запрос на регистрацию нового пользователя.
     *
     * @param userCredentialsDto данные для регистрации
     * @return данные пользователя
     */
    @Override
    @PostMapping("/register")
    @ResponseStatus(code = HttpStatus.CREATED)
    public Mono<UserDtoResponse> register(@Valid @RequestBody UserCredentialsRequestDto userCredentialsDto) {
        return authenticationService.register(userCredentialsDto);
    }

    /**
     * Запрос на аутентификацию пользователя.
     *
     * @param userCredentialsDto данные для аутентификации
     * @return JWT токен
     */
    @Override
    @PostMapping("/login")
    @ResponseStatus(code = HttpStatus.OK)
    public Mono<JwtAuthenticationDto> login(@Valid @RequestBody UserCredentialsRequestDto userCredentialsDto) {
        log.debug(LogType.DEBUG_API_REQUEST.getMessage(), "POST: /api/auth/login");
        return authenticationService.login(userCredentialsDto);
    }

    /**
     * Запрос на обновление JWT токена.
     *
     * @param refreshTokenDto данные для обновления
     * @return JWT токен
     */
    @Override
    @PostMapping("/refresh")
    @ResponseStatus(code = HttpStatus.OK)
    public Mono<JwtAuthenticationDto> refresh(@Valid @RequestBody RefreshTokenDto refreshTokenDto) {
        return authenticationService.refreshToken(refreshTokenDto);
    }

    /**
     * Выход пользователя из системы.
     * @param userDetails данные пользователя
     * @return Mono<Void>
     */
    @Override
    @PostMapping("/logout")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public Mono<Void> logout(@AuthenticationPrincipal UserDetails userDetails) {
        return authenticationService.logout(userDetails.getUsername());
    }
}
