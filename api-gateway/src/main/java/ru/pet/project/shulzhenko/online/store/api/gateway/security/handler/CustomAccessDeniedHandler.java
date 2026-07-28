package ru.pet.project.shulzhenko.online.store.api.gateway.security.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.dto.ErrorResponse;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;

import java.security.Principal;
import java.time.Instant;

/**
 * Обработчик отказа в доступе для Spring Security.
 *
 * <p>Реализует интерфейс {@link AccessDeniedHandler} и вызывается,
 * когда аутентифицированный пользователь пытается получить доступ к ресурсу,
 * на который у него нет прав.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomAccessDeniedHandler implements ServerAccessDeniedHandler {

    private final ObjectMapper objectMapper;

    /**
     * Формирует ошибку в случае, когда у пользователя нет прав на запрашиваемый ресурс.
     * @param exchange контейнер, содержащий HTTP запрос и ответ
     * @param denied исключение AccessDeniedException
     * @return Mono<Void> для асинхронной обработки
     */
    @Override
    public Mono<Void> handle(ServerWebExchange exchange, AccessDeniedException denied) {
        ServerHttpResponse response = exchange.getResponse();
        String uri = exchange.getRequest().getURI().toString();
        return exchange.getPrincipal()
                .map(Principal::getName)
                .defaultIfEmpty("anonymous")
                .flatMap(username -> {
                    log.warn(LogType.ACCESS_DENIED.getMessage(), username, uri);
                    ErrorResponse errorResponse = ErrorResponse.builder()
                            .code(ErrorType.NO_PERMISSION.name())
                            .message(ErrorType.NO_PERMISSION.getMessage())
                            .status(ErrorType.NO_PERMISSION.getStatus().value())
                            .path(uri)
                            .timestamp(Instant.now())
                            .build();
                    response.setStatusCode(HttpStatus.FORBIDDEN);
                    response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                    byte[] bytes;
                    try {
                        bytes = objectMapper.writeValueAsBytes(errorResponse);
                    } catch (JsonProcessingException e) {
                        log.error(LogType.FAILED_TO_SERIALIZE_ERROR_RESPONSE.getMessage(), e);
                        return Mono.error(e);
                    }
                    DataBuffer buffer = response.bufferFactory().wrap(bytes);
                    return response.writeWith(Mono.just(buffer));
                });
    }
}