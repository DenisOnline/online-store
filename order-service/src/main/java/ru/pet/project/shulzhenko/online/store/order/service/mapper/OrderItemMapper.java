package ru.pet.project.shulzhenko.online.store.order.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.pet.project.shulzhenko.online.store.order.service.dto.response.OrderItemsDtoResponse;
import ru.pet.project.shulzhenko.grpc.GrpcProduct;

import java.math.BigDecimal;

/**
 * Маппер для преобразования GrpcProduct в OrderItemsDtoResponse
 */
@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    /**
     * Метод для преобразования GrpcProduct в OrderItemsDtoResponse
     * @param grpcProduct продукт
     * @return преобразованный продукт DTO
     */
    @Mapping(target = "productId", source = "productId")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "quantity", source = "quantity")
    @Mapping(target = "price", source = "price", qualifiedByName = "doubleToBigDecimal")
    @Mapping(target = "sale", source = "sale", qualifiedByName = "doubleToBigDecimal")
    OrderItemsDtoResponse toDto(GrpcProduct grpcProduct);

    /**
     * Метод для преобразования double в BigDecimal
     * @param value значение типа double
     * @return преобразованное значение типа BigDecimal
     */
    @Named("doubleToBigDecimal")
    default BigDecimal doubleToBigDecimal(double value) {
        return BigDecimal.valueOf(value);
    }

}