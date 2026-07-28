package ru.pet.project.shulzhenko.online.store.inventory.service.service;

import ru.pet.project.shulzhenko.grpc.GrpcProductsRequest;
import ru.pet.project.shulzhenko.grpc.GrpcProductsResponse;
import ru.pet.project.shulzhenko.online.store.common.core.dto.request.OrderItemsDto;
import ru.pet.project.shulzhenko.online.store.inventory.service.dto.request.ProductDtoRequest;
import ru.pet.project.shulzhenko.online.store.inventory.service.dto.response.ProductDtoResponse;
import ru.pet.project.shulzhenko.online.store.inventory.service.entity.Product;

import java.util.List;
import java.util.UUID;

/**
 * Интерфесейс сервисного слоя по работе с продуктами
 */
public interface ProductService {

    /**
     * Метод получения всех продуктов
     * @return список всех продуктов
     */
    List<ProductDtoResponse> getAllProducts();

    /**
     * Метод получения продукта по id
     * @param id id продукта
     * @return продукт
     */
    ProductDtoResponse getProductById(UUID id);

    /**
     * Метод создания продукта
     * @param dto данные продукта
     * @return созданный продукт
     */
    ProductDtoResponse createProduct(ProductDtoRequest dto);

    /**
     * Метод удаления продукта по id
     * @param id id продукта
     */
    void deleteProductById(UUID id);

    /**
     * Метод для списания зарезервированных продуктов
     * @param itemsDto список продуктов
     */
    void writeOffReservedProductsByIds(List<OrderItemsDto> itemsDto);

    /**
     * Метод для возврата списанных продуктов
     * @param itemsDto список продуктов, которые нужно вернуть
     */
    void compensationReserved(List<OrderItemsDto> itemsDto);

    /**
     * Метод для резервирования продуктов
     * @param request данные для резервирования продуктов
     * @return GrpcProductsResponse ответ с данными о резервировании для gRPC клиента
     */
    GrpcProductsResponse reserveProducts(GrpcProductsRequest request);

}