package ru.pet.project.shulzhenko.online.store.api.gateway.controller.annotation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.MediaType;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.jwt.JwtAuthenticationDto;
import ru.pet.project.shulzhenko.online.store.common.core.configuration.annotation.ApiDocumentationJwtValidationFailedResponse400;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Operation(
        summary = "Обновление accessToken",
        description = "Endpoint для обновления accessToken",
        security = @SecurityRequirement(name = "bearer-jwt"),
        responses = {
                @ApiResponse(
                        responseCode = "200",
                        description = "accessToken успешно обновлен",
                        content = @Content(
                                mediaType = MediaType.APPLICATION_JSON_VALUE,
                                schema = @Schema(implementation = JwtAuthenticationDto.class)
                        )
                )
        }
)
@ApiDocumentationJwtValidationFailedResponse400
public @interface ApiDocumentationRefresh {
}