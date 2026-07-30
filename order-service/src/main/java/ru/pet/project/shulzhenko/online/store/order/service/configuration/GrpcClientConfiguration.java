package ru.pet.project.shulzhenko.online.store.order.service.configuration;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.extern.log4j.Log4j2;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.pet.project.shulzhenko.grpc.ProductServiceGrpc;

/**
 * Класс конфигурации gRPC-клиента
 */
@Log4j2
@Configuration
public class GrpcClientConfiguration {

    @Bean
    public ManagedChannel inventoryChannel() {
        return ManagedChannelBuilder
                .forAddress("localhost", 9091)
                .usePlaintext()
                .build();
    }

    @Bean
    public ProductServiceGrpc.ProductServiceBlockingStub productServiceBlockingStub(
            ManagedChannel inventoryChannel
    ) {
        return ProductServiceGrpc.newBlockingStub(inventoryChannel);
    }
}