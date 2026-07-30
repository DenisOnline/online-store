package ru.pet.project.shulzhenko.online.store.order.service.configuration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;
import ru.pet.project.shulzhenko.online.store.order.service.service.processor.RetryableTaskProcessor;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(RetryableTaskProperties.class)
public class RetryableTaskConfiguration {

    @Bean
    public Map<RetryableTaskType, RetryableTaskProcessor> retryableTaskProcessors(
            List<RetryableTaskProcessor> processors
    ) {
        return processors.stream()
                .collect(Collectors.toMap(
                        RetryableTaskProcessor::getType,
                        Function.identity()
                ));
    }

}