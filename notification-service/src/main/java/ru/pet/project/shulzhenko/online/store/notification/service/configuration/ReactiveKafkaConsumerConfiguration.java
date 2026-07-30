package ru.pet.project.shulzhenko.online.store.notification.service.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import reactor.kafka.receiver.ReceiverOptions;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.envelope.KafkaEventEnvelope;
import ru.pet.project.shulzhenko.online.store.common.core.util.KafkaTopicAndGroup;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Конфигурация для реактивного Kafka консьюмера
 */
@Configuration
public class ReactiveKafkaConsumerConfiguration {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ReceiverOptions<String, KafkaEventEnvelope> orderReceiverOptions(ObjectMapper objectMapper) {

        Map<String, Object> config = new HashMap<>();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, KafkaTopicAndGroup.NOTIFICATION_GROUP);
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JsonDeserializer.class);

        JsonDeserializer<KafkaEventEnvelope> deserializer =
                new JsonDeserializer<>(KafkaEventEnvelope.class, objectMapper, false);

        return ReceiverOptions.<String, KafkaEventEnvelope>create(config)
                .withValueDeserializer(deserializer)
                .subscription(Collections.singleton(KafkaTopicAndGroup.NOTIFICATION_TOPIC));
    }
}