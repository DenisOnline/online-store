package ru.pet.project.shulzhenko.online.store.api.gateway.grpc;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.grpc.server.service.GrpcService;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.grpc.GrpcUserRequest;
import ru.pet.project.shulzhenko.grpc.GrpcUserResponse;
import ru.pet.project.shulzhenko.grpc.ReactorUserServiceGrpc;
import ru.pet.project.shulzhenko.online.store.api.gateway.entity.User;
import ru.pet.project.shulzhenko.online.store.api.gateway.repository.UserRepository;
import ru.pet.project.shulzhenko.online.store.common.core.exception.UserException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;

import java.util.UUID;

/**
 * Сервис для работы с пользователями через gRPC
 */
@Log4j2
@GrpcService
@RequiredArgsConstructor
public class UserGrpcService extends ReactorUserServiceGrpc.UserServiceImplBase {

    private final UserRepository userRepository;

    /**
     * Метод для получения email по id пользователя
     * @param request - запрос с id пользователя
     * @return ответ с email пользователя
     */
    @Override
    public Mono<GrpcUserResponse> getEmailById(Mono<GrpcUserRequest> request) {
        return request.map(req -> UUID.fromString(req.getUserId()))
                .flatMap(userRepository::findById)
                .switchIfEmpty(
                        Mono.error(new UserException(
                                ErrorType.NO_SUCH_USER_BY_UUID,
                                request.map(GrpcUserRequest::getUserId))
                        )
                )
                .map(User::getEmail)
                .map(email -> {
                    log.debug("Отправлен ответ с email: {}", email);
                    return GrpcUserResponse.newBuilder()
                                    .setEmail(email)
                                    .build();
                        }
                );
    }
}