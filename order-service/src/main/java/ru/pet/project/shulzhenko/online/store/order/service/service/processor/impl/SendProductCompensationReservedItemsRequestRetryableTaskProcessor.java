package ru.pet.project.shulzhenko.online.store.order.service.service.processor.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.pet.project.shulzhenko.online.store.common.core.dto.request.OrderItemsDto;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.KafkaProducerService;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.KafkaEvent;
import ru.pet.project.shulzhenko.online.store.common.core.kafka.event.ProductCompensationReservedEvent;
import ru.pet.project.shulzhenko.online.store.order.service.dto.payload.OrderItemPayload;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTask;
import ru.pet.project.shulzhenko.online.store.order.service.entity.RetryableTaskType;
import ru.pet.project.shulzhenko.online.store.order.service.mapper.RetryableTaskMapper;
import ru.pet.project.shulzhenko.online.store.order.service.service.RetryableTaskService;
import ru.pet.project.shulzhenko.online.store.order.service.service.processor.AbstractRetryableTaskProcessor;

import java.util.List;

@Slf4j
@Service
public class SendProductCompensationReservedItemsRequestRetryableTaskProcessor extends AbstractRetryableTaskProcessor {

    private final RetryableTaskMapper retryableTaskMapper;
    private final KafkaProducerService kafkaProducerService;

    public SendProductCompensationReservedItemsRequestRetryableTaskProcessor(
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
            log.info("Компенсация товаров");
            List<OrderItemPayload> orderItemPayloads = retryableTaskMapper.convertJsonToList(
                    retryableTask.getPayload(),
                    OrderItemPayload.class
            );
            List<OrderItemsDto> items = orderItemPayloads.stream()
                    .map(item -> new OrderItemsDto(item.getProductId(), item.getQuantity()))
                    .toList();
            KafkaEvent event = ProductCompensationReservedEvent.builder()
                    .orderItemDtoRequests(items)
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
        return RetryableTaskType.SEND_COMPENSATION_RESERVED_ITEMS_TO_SERVICE_INVENTORY;
    }
}