package ru.pet.project.shulzhenko.online.store.inventory.service.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import ru.pet.project.shulzhenko.online.store.inventory.service.dto.request.ProductDtoRequest;
import ru.pet.project.shulzhenko.online.store.inventory.service.dto.response.ProductDtoResponse;

import java.util.List;
import java.util.UUID;

/**
 * Описание эндпоинтов
 */
public interface ProductControllerApi {

    /**
     * Метод получения всех продуктов
     * @return список продуктов
     */
    ResponseEntity<List<ProductDtoResponse>> getAllProducts();

    /**
     * Метод получения продукта по id
     * @param id уникальный идентификатор продукта
     * @return продукт
     */
    ResponseEntity<ProductDtoResponse> getProductById(@PathVariable UUID id);

    /**
     * Метод создания продукта
     * @param dto DTO продукта
     * @return созданный продукт
     */
    ResponseEntity<ProductDtoResponse> creatProduct(@Valid @RequestBody ProductDtoRequest dto);

    /**
     * Метод удаления продукта по id
     * @param id уникальный идентификатор продукта
     */
    ResponseEntity<Void> deleteProduct(@PathVariable UUID id);

}