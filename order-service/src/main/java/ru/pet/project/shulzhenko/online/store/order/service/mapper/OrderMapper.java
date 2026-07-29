package ru.pet.project.shulzhenko.online.store.order.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.pet.project.shulzhenko.grpc.GrpcProductItem;
import ru.pet.project.shulzhenko.online.store.order.service.dto.payload.OrderCreatedPayload;
import ru.pet.project.shulzhenko.online.store.order.service.dto.payload.OrderItemPayload;
import ru.pet.project.shulzhenko.online.store.order.service.dto.request.OrderItemDtoRequest;
import ru.pet.project.shulzhenko.online.store.order.service.dto.response.OrderDtoResponse;
import ru.pet.project.shulzhenko.online.store.order.service.dto.response.OrderItemsDtoResponse;
import ru.pet.project.shulzhenko.online.store.order.service.entity.Order;
import ru.pet.project.shulzhenko.online.store.order.service.entity.OrderItem;

import java.util.List;

/**
 * Маппер для конвертации сущностей в DTO
 */
@Mapper(componentModel = "spring")
public interface OrderMapper {

    /**
     * Конвертация сущности в DTO
     * @param order сущность
     * @return DTO
     */
    @Mapping(source = "id", target = "orderId")
    OrderDtoResponse toDto(Order order);

    List<GrpcProductItem> toGrpcItems(List<OrderItemDtoRequest> dtoList);

    /**
     * Конвертация сущности в DTO
     * @param item сущность
     * @return DTO
     */
    OrderItemsDtoResponse toItemDto(OrderItem item);

    OrderItemPayload toPayloadItem(OrderItem item);

    @Mapping(source = "id", target = "orderId")
    @Mapping(source = "items", target = "items")
    OrderCreatedPayload toPayload(Order order);

    @Mapping(target = "totalPrice", ignore = true)
    OrderItemPayload toPayload(OrderItemsDtoResponse dto);

    default GrpcProductItem toGrpcItem(OrderItemDtoRequest dto) {
        if (dto == null) {
            return null;
        }

        return GrpcProductItem.newBuilder()
                .setProductId(dto.getProductId().toString())
                .setQuantity(dto.getQuantity())
                .build();
    }
}