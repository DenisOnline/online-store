package ru.pet.project.shulzhenko.online.store.order.service.service.processor.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.KafkaProducerService;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.KafkaEvent;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.OrderCreationErrorEvent;
import ru.pet.project.shulzhenko.online.store.order.service.dto.payload.OrderCreationErrorPayload;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;
import ru.pet.project.shulzhenko.online.store.order.service.mapper.RetryableTaskMapper;
import ru.pet.project.shulzhenko.online.store.order.service.service.RetryableTaskService;
import ru.pet.project.shulzhenko.online.store.order.service.service.processor.AbstractRetryableTaskProcessor;

@Slf4j
@Service
public class SendNotificationCreatedOrderErrorRequestRetryableTaskProcessor extends AbstractRetryableTaskProcessor {

    private final RetryableTaskMapper retryableTaskMapper;
    private final KafkaProducerService kafkaProducerService;

    public SendNotificationCreatedOrderErrorRequestRetryableTaskProcessor(
            RetryableTaskService retryableTaskService,
            RetryableTaskMapper retryableTaskMapper,
            KafkaProducerService kafkaProducerService
    ) {
        super(retryableTaskService);
        this.retryableTaskMapper = retryableTaskMapper;
        this.kafkaProducerService = kafkaProducerService;
    }

    @Override
    protected boolean processRetryableTask(RetryableTask retryableTask) {
        log.info("Уведомление о том, что заказ отменился");
        try {
            OrderCreationErrorPayload orderCreationErrorPayload = retryableTaskMapper.convertJsonToPayload(
                    retryableTask.getPayload(),
                    OrderCreationErrorPayload.class
            );
            KafkaEvent event = OrderCreationErrorEvent.builder()
                    .userId(orderCreationErrorPayload.getUserId())
                    .totalPrice(orderCreationErrorPayload.getTotalPrice())
                    .build();
            kafkaProducerService.send(event);
            return true;
        } catch (Exception e) {
            log.error("Compensation send failed", e);
            return false;
        }
    }

    @Override
    public RetryableTaskType getType() {
        return RetryableTaskType.SEND_CREATED_ERROR_ORDER_TO_SERVICE_NOTIFICATION;
    }
}