package ru.pet.project.shulzhenko.online.store.notification.service.mapper;

import org.mapstruct.Mapper;
import ru.pet.project.shulzhenko.online.store.notification.service.dto.response.OrdersDtoResponse;
import ru.pet.project.shulzhenko.online.store.notification.service.entity.Order;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    /**
     * маппер dto в entity
     *
     * @param dto
     * @return
     */
    Order toEntity(OrdersDtoResponse dto);

    /**
     * маппер entity в dto
     * @param order
     * @return
     */
    OrdersDtoResponse toDto(Order order);

}