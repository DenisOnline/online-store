package ru.pet.project.shulzhenko.online.store.notification.service.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.pet.project.shulzhenko.online.store.notification.service.template.EmailTemplate;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Конфигурация для инициализации шаблонов писем
 */
@Configuration
public class EmailTemplatesConfiguration {

    @Bean
    public Map<Class<?>, EmailTemplate<?>> emailTemplates(List<EmailTemplate<?>> templates) {
        return templates.stream()
                .collect(
                        Collectors.toMap(
                                EmailTemplate::getEventClass,
                                Function.identity()
                        )
                );
    }
}