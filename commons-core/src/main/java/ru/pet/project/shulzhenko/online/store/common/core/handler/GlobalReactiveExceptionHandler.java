package ru.pet.project.shulzhenko.online.store.common.core.handler;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.dto.ErrorResponse;
import ru.pet.project.shulzhenko.online.store.common.core.exception.BaseException;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;

import java.time.Instant;
import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.REACTIVE)
public class GlobalReactiveExceptionHandler {

    /**
     * Обработчик ошибок валидации WebExchangeBindException.
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleWebExchangeBindException(
            WebExchangeBindException ex,
            ServerWebExchange exchange
    ) {
        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));

        log.warn("Validation failed: {}", errors);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorType.VALIDATION_FAILED.name())
                .message("Ошибка валидации: " + errors)
                .status(HttpStatus.BAD_REQUEST.value())
                .path(exchange.getRequest().getPath().value())
                .timestamp(Instant.now())
                .build();

        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex,
            ServerWebExchange exchange
    ) {
        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));

        log.warn("MethodArgumentNotValidException: {}", errors);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorType.VALIDATION_FAILED.name())
                .message("Ошибка валидации: " + errors)
                .status(HttpStatus.BAD_REQUEST.value())
                .path(exchange.getRequest().getPath().value())
                .timestamp(Instant.now())
                .build();

        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse));
    }

    /**
     * Обработчик исключений {@link UserException}.
     */
    @ExceptionHandler(UserException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleUserException(UserException ex, ServerWebExchange exchange) {
        ErrorType errorType = ex.getErrorType();

        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(errorType.name())
                .message(ex.getMessage())
                .status(errorType.getStatus().value())
                .path(exchange.getRequest().getPath().value())
                .timestamp(Instant.now())
                .build();

        log.error("UserException: errorType={}, message={}, path={}",
                errorType.name(),
                ex.getMessage(),
                exchange.getRequest().getPath().value(),
                ex
        );

        return Mono.just(ResponseEntity.status(errorType.getStatus()).body(errorResponse));
    }

    /**
     * Обработчик исключений {@link BaseException}.
     */
    @ExceptionHandler(BaseException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleServiceException(BaseException ex, ServerWebExchange exchange) {
        ErrorType errorType = ex.getErrorType();

        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(errorType.name())
                .message(ex.getMessage())
                .status(errorType.getStatus().value())
                .path(exchange.getRequest().getPath().value())
                .timestamp(Instant.now())
                .build();

        log.error(LogType.SERVICE_EXCEPTION.getMessage(),
                ex.getClass().getSimpleName(),
                ex.getErrorType().name(),
                ex.getMessage(),
                ex
        );

        return Mono.just(ResponseEntity.status(errorType.getStatus()).body(errorResponse));
    }

    /**
     * Обработчик исключений, связанных с некорректным JSON
     * (например, неверное значение enum).
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleInvalidEnum(
            HttpMessageNotReadableException ex,
            ServerHttpRequest request
    ) {
        Throwable cause = ex.getCause();
        String message;
        if (cause instanceof InvalidFormatException invalidFormatEx && invalidFormatEx.getTargetType().isEnum()) {
            String acceptedValues = Arrays.stream(invalidFormatEx.getTargetType().getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            message = String.format(
                    ErrorType.INVALID_VALUE_S_ACCEPTED_VALUES_S.getMessage(),
                    invalidFormatEx.getValue(),
                    acceptedValues
            );
        } else {
            message = ex.getMessage();
        }
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorType.INVALID_REQUEST.name())
                .message(message)
                .status(ErrorType.INVALID_REQUEST.getStatus().value())
                .path(request.getPath().value())
                .timestamp(Instant.now())
                .build();
        log.warn(LogType.INVALID_REQUEST_BODY.getMessage(), message);
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse));
    }

    /**
     * Обработчик исключений {@link AuthorizationDeniedException}.
     */
    @ExceptionHandler(AuthorizationDeniedException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleAuthorizationDenied(
            ServerWebExchange exchange
    ) {
        ErrorResponse error = ErrorResponse.builder()
                .code(ErrorType.NO_PERMISSION_ADMIN_OR_OWNER.name())
                .message(ErrorType.NO_PERMISSION_ADMIN_OR_OWNER.getMessage())
                .status(ErrorType.NO_PERMISSION_ADMIN_OR_OWNER.getStatus().value())
                .path(exchange.getRequest().getPath().value())
                .timestamp(Instant.now())
                .build();

        log.warn(LogType.ACCESS_DENIED.getMessage());

        return Mono.just(
                ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(error)
        );
    }

    /**
     * Обработчик любых других исключений.
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ErrorResponse>> handleGenericException(
            Exception ex,
            ServerHttpRequest request
    ) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code(ErrorType.NO_PERMISSION_ADMIN_OR_OWNER.name())
                .message(ex.getMessage())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .path(request.getPath().value())
                .timestamp(Instant.now())
                .build();

        log.error(
                LogType.UNEXPECTED_EXCEPTION.getMessage(),
                ex.getMessage(),
                ex
        );

        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse));
    }
}