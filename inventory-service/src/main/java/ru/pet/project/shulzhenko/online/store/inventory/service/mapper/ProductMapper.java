package ru.pet.project.shulzhenko.online.store.inventory.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.pet.project.shulzhenko.online.store.inventory.service.dto.request.ProductDtoRequest;
import ru.pet.project.shulzhenko.online.store.inventory.service.dto.response.ProductDtoResponse;
import ru.pet.project.shulzhenko.online.store.inventory.service.entity.Product;

/**
 * Маппер для преобразования сущностей продуктов в DTO и обратно
 */
@Mapper(componentModel = "spring")
public interface ProductMapper {

    /**
     * Метод преобразования DTO в сущность
     * @param dto запрос продукта
     * @return сущность
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "reserved", constant = "0")
    Product toEntity(ProductDtoRequest dto);

    /**
     * Метод преобразования сущности в DTO
     * @param product сущность продукта
     * @return DTO продукта
     */
    ProductDtoResponse toDto(Product product);

}