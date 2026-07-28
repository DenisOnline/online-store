package ru.pet.project.shulzhenko.online.store.api.gateway.controller.annotation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.MediaType;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.request.UserCredentialsRequestDto;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.common.core.configuration.annotation.ApiDocumentationValidationFailedResponse400;
import ru.pet.project.shulzhenko.online.store.common.core.dto.ErrorResponse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Operation(
        summary = "Регистрация нового пользователя",
        description = "Endpoint регистрации нового пользователя с ролью USER",
        security = @SecurityRequirement(name = "bearer-jwt"),
        requestBody = @RequestBody(
                description = "Данные для регистрации нового пользователя",
                required = true,
                content = @Content(schema = @Schema(implementation = UserCredentialsRequestDto.class))
        ),
        responses = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Пользователь успешно зарегистрирован",
                        content = @Content(
                                mediaType = MediaType.APPLICATION_JSON_VALUE,
                                schema = @Schema(implementation = UserDtoResponse.class)
                        )
                ),
                @ApiResponse(
                        responseCode = "409",
                        description = "Такой пользователь уже существует",
                        content = @Content(
                                mediaType = MediaType.APPLICATION_JSON_VALUE,
                                schema = @Schema(implementation = ErrorResponse.class)
                        )
                )
        }
)
@ApiDocumentationValidationFailedResponse400
public @interface ApiDocumentationRegister {
}