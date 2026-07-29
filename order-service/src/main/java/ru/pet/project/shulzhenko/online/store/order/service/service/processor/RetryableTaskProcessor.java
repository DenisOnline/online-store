package ru.pet.project.shulzhenko.online.store.order.service.service.processor;

import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;

import java.util.List;

public interface RetryableTaskProcessor {
    void processRetryableTasks(List<RetryableTask> retryableTasks);
    RetryableTaskType getType();
}