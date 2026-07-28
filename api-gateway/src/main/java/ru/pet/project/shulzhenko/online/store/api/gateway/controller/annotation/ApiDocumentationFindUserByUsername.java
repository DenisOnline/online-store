package ru.pet.project.shulzhenko.online.store.api.gateway.controller.annotation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.MediaType;
import ru.pet.project.shulzhenko.online.store.api.gateway.dto.response.UserDtoResponse;
import ru.pet.project.shulzhenko.online.store.common.core.configuration.annotation.ApiDocumentationJwtValidationFailedResponse400;
import ru.pet.project.shulzhenko.online.store.common.core.configuration.annotation.ApiDocumentationNoPermissionResponse403;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Operation(
        summary = "Поиск пользователя по UUID",
        description = "Endpoint предоставляет информацию о пользователе по его username. Доступен только авторизованным пользователям",
        security = @SecurityRequirement(name = "bearer-jwt"),
        responses = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Получена информация о пользователе по username",
                        content = @Content(
                                mediaType = MediaType.APPLICATION_JSON_VALUE,
                                schema = @Schema(implementation = UserDtoResponse.class)
                        )
                )
        }
)
@ApiDocumentationJwtValidationFailedResponse400
@ApiDocumentationNoPermissionResponse403
@ApiDocumentationNoSuchUserResponse404
public @interface ApiDocumentationFindUserByUsername {
}
