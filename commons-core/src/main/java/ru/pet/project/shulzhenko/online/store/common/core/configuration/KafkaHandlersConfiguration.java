package ru.pet.project.shulzhenko.online.store.common.core.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.handler.KafkaEventHandler;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaEventType;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Регистрация хендлеров для обработки евентов Kafka
 */
@Configuration
public class KafkaHandlersConfiguration {

    @Bean
    public Map<KafkaEventType, KafkaEventHandler<?>> kafkaEventHandlers(List<KafkaEventHandler<?>> handlers) {
        handlers.forEach(h ->
                System.out.println("KAFKA HANDLER FOUND: " + h.getClass().getName()
                                   + " -> " + h.getEventType())
        );
        return handlers.stream()
                .collect(Collectors.toMap(
                        KafkaEventHandler::getEventType,
                        Function.identity()
                ));
    }
}