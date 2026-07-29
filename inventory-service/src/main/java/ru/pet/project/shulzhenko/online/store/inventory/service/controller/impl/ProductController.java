package ru.pet.project.shulzhenko.online.store.inventory.service.controller.impl;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ru.pet.project.shulzhenko.online.store.inventory.service.service.ProductService;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;
import ru.pet.project.shulzhenko.online.store.inventory.service.controller.ProductControllerApi;
import ru.pet.project.shulzhenko.online.store.inventory.service.dto.request.ProductDtoRequest;
import ru.pet.project.shulzhenko.online.store.inventory.service.dto.response.ProductDtoResponse;

import java.util.List;
import java.util.UUID;

/**
 * Контроллер для обработки запросов связанных с продуктами
 */
@Log4j2
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
@Transactional(readOnly = true)
public class ProductController implements ProductControllerApi {

    private final ProductService productService;

    /**
     * Метод получения всех продуктов
     * @return список продуктов
     */
    @Override
    @GetMapping
    public ResponseEntity<List<ProductDtoResponse>> getAllProducts() {
        log.info(LogType.DEBUG_API_REQUEST.getMessage(), "GET: /api/products");
        List<ProductDtoResponse> products = productService.getAllProducts();
        log.info(LogType.DEBUG_API_RESPONSE.getMessage(), "GET: /api/products");
        return ResponseEntity.ok(products);
    }

    /**
     * Метод получения продукта по id
     * @param id уникальный идентификатор продукта
     * @return продукт
     */
    @Override
    @GetMapping("/{id}")

    public ResponseEntity<ProductDtoResponse> getProductById(@PathVariable UUID id) {
        log.info(LogType.DEBUG_API_REQUEST.getMessage(), "GET: /api/products/{}", id);
        ProductDtoResponse product = productService.getProductById(id);
        log.info(LogType.DEBUG_API_RESPONSE.getMessage(), "GET: /api/products/{}", id);
        return ResponseEntity.ok(product);
    }

    /**
     * Метод создания продукта
     * @param dto DTO продукта
     * @return созданный продукт
     */
    @Override
    @Transactional
    @PostMapping
    public ResponseEntity<ProductDtoResponse> creatProduct(@Valid @RequestBody ProductDtoRequest dto) {
        log.info(LogType.DEBUG_API_REQUEST.getMessage(), "POST: /api/products");
        ProductDtoResponse creatProduct = productService.createProduct(dto);
        log.info(LogType.DEBUG_API_RESPONSE.getMessage(), "POST: /api/products");
        return ResponseEntity.status(HttpStatus.CREATED).body(creatProduct);
    }

    /**
     * Метод удаления продукта по id
     * @param id уникальный идентификатор продукта
     */
    @Override
    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id) {
        log.info(LogType.DEBUG_API_REQUEST.getMessage(), "DELETE: /api/products/{}", id);
        productService.deleteProductById(id);
        log.info(LogType.DEBUG_API_RESPONSE.getMessage(), "DELETE: /api/products/{}", id);
        return ResponseEntity.noContent().build();
    }
}