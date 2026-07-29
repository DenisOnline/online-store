package ru.pet.project.shulzhenko.online.store.notification.service.scheduler;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryStatus;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.notification.service.service.EmailSenderService;
import ru.pet.project.shulzhenko.online.store.notification.service.service.RetryableTaskService;
import ru.pet.project.shulzhenko.online.store.notification.service.template.EmailMessage;

/**
 * Шедулер для обработки задач с ошибками
 */
@Component
@RequiredArgsConstructor
public class RetryableTaskScheduler {
    private final RetryableTaskService retryableTaskService;
    private final EmailSenderService emailSenderService;
    private final ObjectMapper objectMapper;

    /**
     * Поиск задач для обработки каждые 30 секунд
     */
    @Scheduled(fixedDelay = 30000)
    public void process() {
        retryableTaskService.findRetryByStatus(RetryStatus.PENDING)
                .flatMap(this::processTask)
                .subscribe();
    }

    /**
     * Обработка задачи
     * @param task задача  для обработки
     * @return Mono<Void>
     */
    private Mono<Void> processTask(RetryableTask task) {
        return Mono.fromCallable(() ->
                        objectMapper.readValue(
                                task.getPayload(),
                                EmailMessage.class
                        )
                )
                .flatMap(emailSenderService::send)
                .then(retryableTaskService.remarkStatus(task.getId(), RetryStatus.SUCCESS))
                .onErrorResume(ex ->
                        retryableTaskService.incrementRetry(
                                task.getId(),
                                ex
                        )
                );
    }
}
