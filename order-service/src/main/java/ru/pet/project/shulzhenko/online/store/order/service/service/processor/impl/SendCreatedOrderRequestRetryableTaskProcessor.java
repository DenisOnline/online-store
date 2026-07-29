package ru.pet.project.shulzhenko.online.store.order.service.service.processor.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.KafkaProducerService;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.KafkaEvent;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.OrderCreatedEvent;
import ru.pet.project.shulzhenko.online.store.order.service.dto.payload.OrderCreatedPayload;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;
import ru.pet.project.shulzhenko.online.store.order.service.mapper.RetryableTaskMapper;
import ru.pet.project.shulzhenko.online.store.order.service.service.RetryableTaskService;
import ru.pet.project.shulzhenko.online.store.order.service.service.processor.AbstractRetryableTaskProcessor;

@Slf4j
@Service
public class SendCreatedOrderRequestRetryableTaskProcessor extends AbstractRetryableTaskProcessor {

    private final RetryableTaskMapper retryableTaskMapper;
    private final KafkaProducerService kafkaProducerService;

    public SendCreatedOrderRequestRetryableTaskProcessor(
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
            orderCreatedPayload.getItems().forEach(product -> {
                log.info("Продукт отправлен в Kafka");
                KafkaEvent event = OrderCreatedEvent.builder()
                        .orderId(orderCreatedPayload.getOrderId())
                        .productId(product.getProductId())
                        .quantity(product.getQuantity())
                        .price(product.getPrice())
                        .sale(product.getSale())
                        .totalPrice(product.getTotalPrice())
                        .userId(orderCreatedPayload.getUserId())
                        .createdAt(orderCreatedPayload.getCreatedAt())
                        .build();
                kafkaProducerService.send(event);
            });
            return true;
        } catch (Exception e) {
            log.error("Compensation send failed", e);
            return false;
        }
    }

    @Override
    public RetryableTaskType getType() {
        return RetryableTaskType.SEND_CREATED_ORDER_TO_SERVICE_NOTIFICATION;
    }
}