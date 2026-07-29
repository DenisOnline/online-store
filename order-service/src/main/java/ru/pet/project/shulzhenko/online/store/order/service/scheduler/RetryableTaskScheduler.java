package ru.pet.project.shulzhenko.online.store.order.service.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;
import ru.pet.project.shulzhenko.online.store.order.service.service.RetryableTaskService;
import ru.pet.project.shulzhenko.online.store.order.service.service.processor.RetryableTaskProcessor;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class RetryableTaskScheduler {

    private final RetryableTaskService retryableTaskService;
    private final Map<RetryableTaskType, RetryableTaskProcessor> taskProcessors;

    @Scheduled(fixedDelayString = "${retryabletask.schedulerRate}")
    public void executeRetryableTasks() {
        for (Map.Entry<RetryableTaskType, RetryableTaskProcessor> entry : taskProcessors.entrySet()) {
            var taskType = entry.getKey();
            var taskProcessor = entry.getValue();
            log.info("Обрабатываем задачи для type: {}", taskType);

            var retryableTasks = retryableTaskService.getRetryableTasksForProcessing(taskType);

            if(retryableTasks.isEmpty()) {
                log.info("Нет задач для type: {}", taskType);
                continue;
            }
            taskProcessor.processRetryableTasks(retryableTasks);
        }
    }
}