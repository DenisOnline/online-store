package ru.pet.project.shulzhenko.online.store.api.gateway.controller.annotation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import ru.pet.project.shulzhenko.online.store.common.core.configuration.annotation.ApiDocumentationJwtValidationFailedResponse400;
import ru.pet.project.shulzhenko.online.store.common.core.configuration.annotation.ApiDocumentationNoPermissionResponse403;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Operation(
        summary = "Удаление пользователя",
        description = "Endpoint удаляет пользователя по UUID. Доступно только для пользователей с ролью ADMIN.",
        security = @SecurityRequirement(name = "bearer-jwt"),
        responses = {
                @ApiResponse(
                        responseCode = "204",
                        description = "Пользователь успешно удален"
                )
        }
)
@ApiDocumentationJwtValidationFailedResponse400
@ApiDocumentationNoPermissionResponse403
@ApiDocumentationNoSuchUserResponse404
public @interface ApiDocumentationDeleteUserById {
}