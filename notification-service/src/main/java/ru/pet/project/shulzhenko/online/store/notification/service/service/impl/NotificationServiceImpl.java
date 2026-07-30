package ru.pet.project.shulzhenko.online.store.notification.service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.KafkaEvent;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryTaskType;
import ru.pet.project.shulzhenko.online.store.notification.service.service.NotificationService;
import ru.pet.project.shulzhenko.online.store.notification.service.service.RetryableTaskService;
import ru.pet.project.shulzhenko.online.store.notification.service.template.EmailTemplate;

import java.util.Map;

/**
 * Сервис для отправки уведомлений
 */
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final EmailSenderServiceImpl emailSenderService;
    private final RetryableTaskService retryableTaskService;
    private final Map<Class<?>, EmailTemplate<?>> templates;

    @Override
    public Mono<Void> notify(KafkaEvent event) {
        return Mono.defer(() -> getTemplate(event)
                .buildMessage(event)
        ).flatMap(message -> emailSenderService.send(message)
                .onErrorResume(e -> retryableTaskService.save(
                        RetryTaskType.EMAIL,
                        message,
                        e
                ))
        );
    }

    /**
     * Получение шаблона для отправки уведомления
     *
     * @param event объект события
     * @param <T>   тип события
     * @return шаблон для отправки уведомления
     */
    @SuppressWarnings("unchecked")
    private <T extends KafkaEvent> EmailTemplate<T> getTemplate(T event) {
        EmailTemplate<?> template = templates.get(event.getClass());
        if (template == null) {
            throw new RuntimeException(
                    "нет шаблона для события: " + event.getClass());
        }
        return (EmailTemplate<T>) template;
    }
}