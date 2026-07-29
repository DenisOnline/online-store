package ru.pet.project.shulzhenko.online.store.order.service.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.pet.project.shulzhenko.online.store.order.service.configuration.RetryableTaskProperties;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskStatus;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;
import ru.pet.project.shulzhenko.online.store.order.service.mapper.RetryableTaskMapper;
import ru.pet.project.shulzhenko.online.store.order.service.repository.RetryableTaskRepository;
import ru.pet.project.shulzhenko.online.store.order.service.service.RetryableTaskService;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetryableTaskServiceImpl implements RetryableTaskService {

    private final RetryableTaskRepository retryableTaskRepository;
    private final RetryableTaskMapper retryableTaskMapper;
    private final RetryableTaskProperties retryableTaskProperties;

    /**
     * Создание задачи на повторную обработку
     * @param payload данные для повторной обработки
     * @param type тип задачи
     * @param <T> тип данных
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <T> void createRetryableTask(T payload, RetryableTaskType type) {
        RetryableTask retryableTask = retryableTaskMapper.toRetryableTask(payload, type);
        retryableTaskRepository.save(retryableTask);
    }

    /**
     * Создание списка задач на повторную обработку одного типа
     * @param payloads данные для повторной обработки
     * @param type тип задачи
     * @param <T> тип данных
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <T> void createRetryableTasks(List<T> payloads, RetryableTaskType type) {
        List<RetryableTask> retryableTasks = payloads.stream()
                .map(payload -> retryableTaskMapper.toRetryableTask(payload, type))
                .toList();
        retryableTaskRepository.saveAll(retryableTasks);
    }

    /**
     * Создание задачи на повторную обработку нескольких типов
     * @param payload данные для повторной обработки
     * @param types типы задач
     * @param <T> тип данных
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public <T> void createRetryableTasks(T payload, List<RetryableTaskType> types) {
        List<RetryableTask> retryableTasks = types.stream()
                .map(type -> retryableTaskMapper.toRetryableTask(payload, type))
                .toList();
        retryableTaskRepository.saveAll(retryableTasks);
    }

    /**
     * Получение задач на повторную обработку
     * @param type тип задачи
     * @return список задач на повторную обработку
     */
    @Override
    @Transactional
    public List<RetryableTask> getRetryableTasksForProcessing(RetryableTaskType type) {
        var currentTime = Instant.now();
        Pageable pageable = PageRequest.of(0, retryableTaskProperties.getLimit());
        List<RetryableTask> retryableTasks = retryableTaskRepository.findRetryableTaskForProcessing(
                type, currentTime, RetryableTaskStatus.IN_PROGRESS, pageable
        );
        for (RetryableTask retryableTask : retryableTasks) {
            retryableTask.setRetryTime(currentTime.plus(Duration.ofSeconds(retryableTaskProperties.getTimeoutInSeconds())));
        }
        return retryableTasks;
    }

    /**
     * Обновление статуса задач на повторную обработку
     * @param retryableTasks список задач на повторную обработку
     */
    @Override
    @Transactional
    public void markRetryableTasksAsCompleted(List<RetryableTask> retryableTasks) {
        for (RetryableTask retryableTask : retryableTasks) {
            retryableTask.setStatus(RetryableTaskStatus.SUCCESS);
        }
        retryableTaskRepository.saveAll(retryableTasks);
    }
}