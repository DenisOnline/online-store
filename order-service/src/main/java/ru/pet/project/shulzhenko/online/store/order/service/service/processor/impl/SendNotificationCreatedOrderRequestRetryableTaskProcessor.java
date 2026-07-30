package ru.pet.project.shulzhenko.online.store.order.service.service.processor.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.KafkaProducerService;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.KafkaEvent;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.NotificationCreatedEvent;
import ru.pet.project.shulzhenko.online.store.order.service.dto.payload.OrderCreatedPayload;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;
import ru.pet.project.shulzhenko.online.store.order.service.mapper.RetryableTaskMapper;
import ru.pet.project.shulzhenko.online.store.order.service.service.RetryableTaskService;
import ru.pet.project.shulzhenko.online.store.order.service.service.processor.AbstractRetryableTaskProcessor;

@Slf4j
@Service
public class SendNotificationCreatedOrderRequestRetryableTaskProcessor extends AbstractRetryableTaskProcessor {

    private final RetryableTaskMapper retryableTaskMapper;
    private final KafkaProducerService kafkaProducerService;

    public SendNotificationCreatedOrderRequestRetryableTaskProcessor(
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
        try {
            OrderCreatedPayload orderCreatedPayload = retryableTaskMapper.convertJsonToPayload(
                    retryableTask.getPayload(),
                    OrderCreatedPayload.class
            );

            KafkaEvent event = NotificationCreatedEvent.builder()
                    .orderId(orderCreatedPayload.getOrderId())
                    .quantity(orderCreatedPayload.getItems().size())
                    .totalPrice(orderCreatedPayload.getTotalPrice())
                    .userId(orderCreatedPayload.getUserId())
                    .build();

            kafkaProducerService.send(event);
            log.info("Уведомление о создании заказа отправлено в kafka");
            return true;
        } catch (Exception e) {
            log.error("Compensation send failed", e);
            return false;
        }
    }

    @Override
    public RetryableTaskType getType() {
        return RetryableTaskType.SEND_NOTIFICATION_CREATED_ORDER_TO_SERVICE_NOTIFICATION;
    }
}
