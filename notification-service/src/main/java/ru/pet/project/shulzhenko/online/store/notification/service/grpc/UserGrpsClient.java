package ru.pet.project.shulzhenko.online.store.notification.service.grpc;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import ru.pet.project.shulzhenko.grpc.GrpcUserRequest;
import ru.pet.project.shulzhenko.grpc.UserServiceGrpc;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;

import java.util.UUID;

/**
 * Клиент для работы с сервисом grpc
 */
@Log4j2
@Component
@RequiredArgsConstructor
public class UserGrpsClient {

    private final UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStub;

    /**
     * Получение email пользователя по его id
     *
     * @param userId
     * @return
     */
    public Mono<String> getUserEmailByUserId(UUID userId) {
        log.info(LogType.CREATE_REQUEST_TO_USER_GRPC_SERVICE.getMessage(), userId);
        return Mono.fromCallable(() ->
                userServiceBlockingStub.getEmailById(
                        GrpcUserRequest.newBuilder()
                                .setUserId(userId.toString())
                                .build()
                ).getEmail()
        ).subscribeOn(Schedulers.boundedElastic());
    }
}