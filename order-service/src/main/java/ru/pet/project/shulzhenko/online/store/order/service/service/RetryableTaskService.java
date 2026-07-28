package ru.pet.project.shulzhenko.online.store.order.service.service;

import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;

import java.util.List;

public interface RetryableTaskService {

    <T> void createRetryableTask(T payload, RetryableTaskType type);

    <T> void createRetryableTasks(List<T> payloads, RetryableTaskType type);

    <T> void createRetryableTasks(T payload, List<RetryableTaskType> types);

    List<RetryableTask> getRetryableTasksForProcessing(RetryableTaskType type);

    void markRetryableTasksAsCompleted(List<RetryableTask> retryableTasks);
}