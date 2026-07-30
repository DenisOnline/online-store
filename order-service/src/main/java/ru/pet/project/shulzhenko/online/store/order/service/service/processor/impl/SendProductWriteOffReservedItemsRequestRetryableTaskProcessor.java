package ru.pet.project.shulzhenko.online.store.order.service.service.processor.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pet.project.shulzhenko.online.store.common.core.dto.request.OrderItemsDto;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.KafkaProducerService;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.KafkaEvent;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.ProductReservedEvent;
import ru.pet.project.shulzhenko.online.store.order.service.dto.payload.OrderCreatedPayload;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;
import ru.pet.project.shulzhenko.online.store.order.service.mapper.RetryableTaskMapper;
import ru.pet.project.shulzhenko.online.store.order.service.service.RetryableTaskService;
import ru.pet.project.shulzhenko.online.store.order.service.service.processor.AbstractRetryableTaskProcessor;

import java.util.List;

@Slf4j
@Service
public class SendProductWriteOffReservedItemsRequestRetryableTaskProcessor extends AbstractRetryableTaskProcessor {
    private final RetryableTaskMapper retryableTaskMapper;
    private final KafkaProducerService kafkaProducerService;


    public SendProductWriteOffReservedItemsRequestRetryableTaskProcessor(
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
            log.info("Бронирование товаров");
            OrderCreatedPayload orderCreatedPayload = retryableTaskMapper.convertJsonToPayload(
                    retryableTask.getPayload(),
                    OrderCreatedPayload.class
            );
            List<OrderItemsDto> items = orderCreatedPayload.getItems().stream()
                    .map(i -> new OrderItemsDto(i.getProductId(), i.getQuantity()))
                    .toList();
            KafkaEvent event = ProductReservedEvent.builder()
                    .orderId(orderCreatedPayload.getOrderId())
                    .orderItemDtoRequests(items)
                    .build();
            kafkaProducerService.send(event);
            log.info("Сообщение ушло в кафку");
            return true;
        } catch (Exception e) {
            log.error("Delivery send failed", e);
            return false;
        }
    }

    @Override
    public RetryableTaskType getType() {
        return RetryableTaskType.SEND_WRITE_OFF_RESERVED_ITEMS_TO_SERVICE_INVENTORY;
    }
}