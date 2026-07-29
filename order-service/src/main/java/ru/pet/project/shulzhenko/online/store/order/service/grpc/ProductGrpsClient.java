package ru.pet.project.shulzhenko.online.store.order.service.grpc;

import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import ru.pet.project.shulzhenko.grpc.GrpcProductsRequest;
import ru.pet.project.shulzhenko.grpc.GrpcProductsResponse;
import ru.pet.project.shulzhenko.grpc.ProductServiceGrpc;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;
import ru.pet.project.shulzhenko.online.store.order.service.dto.request.OrderItemDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.response.OrderItemsDtoResponse;
import ru.pet.project.shulzhenko.online.store.order.service.mapper.OrderItemMapper;
import ru.pet.project.shulzhenko.online.store.order.service.mapper.OrderMapper;

import java.util.List;

@Log4j2
@Component
@RequiredArgsConstructor
public class ProductGrpsClient {

    private final ProductServiceGrpc.ProductServiceBlockingStub productServiceBlockingStub;
    private final OrderItemMapper orderItemMapper;
    private final OrderMapper orderMapper;

    /**
     * Метод для проверки доступности товаров на складе по списку товаров и их количеству
     *
     * @param itemDtoRequests
     * @return
     */
    public List<OrderItemsDtoResponse> checkAvailability(List<OrderItemDtoRequest> itemDtoRequests) {
        log.info(LogType.GENERATING_REQUEST_TO_INVENTORY_SERVICE);
        GrpcProductsRequest request = GrpcProductsRequest.newBuilder()
                .addAllProducts(orderMapper.toGrpcItems(itemDtoRequests))
                .build();
        try {
            log.info(LogType.SENDING_REQUEST_TO_INVENTORY_SERVICE.getMessage());
            GrpcProductsResponse response = productServiceBlockingStub.checkAvailability(request);
            log.info(LogType.GETTING_RESPONSE_FROM_INVENTORY_SERVICE.getMessage(), response.getProductsCount());
            return response.getProductsList().stream()
                    .map(orderItemMapper::toDto)
                    .toList();
        } catch (StatusRuntimeException e) {
            log.error("gRPC ошибка: {} - {}", e.getStatus().getCode(), e.getStatus().getDescription());
            throw e;
        }
    }
}