package ru.pet.project.shulzhenko.online.store.api.gateway.security.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.dto.ErrorResponse;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;

import java.time.Instant;

/**
 * Точка входа для обработки неавторизованных запросов.
 *
 * <p>Реализует интерфейс {@link AuthenticationEntryPoint} и вызывается в Spring Security,
 * когда пользователь пытается получить доступ к защищённому ресурсу без действительного JWT-токена.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationEntryPoint implements ServerAuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    /**
     * Формирует ответ с ошибкой 401 Unauthorized, когда пользователь не авторизован и пытается сделать запрос.
     *
     * <p>Реализует интерфейс {@link ServerAuthenticationEntryPoint} и вызывается в реактивном Spring Security,
     * когда пользователь пытается получить доступ к защищённому ресурсу без действительного JWT-токена.</p>
     */
     @Override
    public Mono<Void> commence(ServerWebExchange exchange, AuthenticationException ex) {
        ServerHttpResponse response = exchange.getResponse();
        ServerHttpRequest request = exchange.getRequest();
        String uri = request.getURI().toString();

        log.warn(LogType.UNAUTHORIZED_ACCESS_URI.getMessage(), uri);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorType.JWT_VALIDATION_FAILED.name())
                .message(ErrorType.JWT_VALIDATION_FAILED.getMessage())
                .status(ErrorType.JWT_VALIDATION_FAILED.getStatus().value())
                .path(uri)
                .timestamp(Instant.now())
                .build();

        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(errorResponse);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error(LogType.FAILED_TO_SERIALIZE_ERROR_RESPONSE.getMessage(), e);
            return Mono.error(e);
        }
    }
}