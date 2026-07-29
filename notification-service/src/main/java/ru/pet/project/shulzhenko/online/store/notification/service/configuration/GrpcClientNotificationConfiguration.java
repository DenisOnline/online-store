package ru.pet.project.shulzhenko.online.store.notification.service.configuration;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.pet.project.shulzhenko.grpc.UserServiceGrpc;

/**
 * Класс конфигурации gRPC-клиента
 */
@Configuration
public class GrpcClientNotificationConfiguration {

    @Bean
    public ManagedChannel inventoryChannel() {
        return ManagedChannelBuilder
                .forAddress("localhost", 9095)
                .usePlaintext()
                .build();
    }

    @Bean
    public UserServiceGrpc.UserServiceBlockingStub userServiceBlockingStub(
            ManagedChannel inventoryChannel
    ) {
        return UserServiceGrpc.newBlockingStub(inventoryChannel);
    }
}