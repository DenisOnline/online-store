package ru.pet.project.shulzhenko.online.store.inventory.service.service.impl;

import io.grpc.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.pet.project.shulzhenko.grpc.GrpcProduct;
import ru.pet.project.shulzhenko.grpc.GrpcProductsRequest;
import ru.pet.project.shulzhenko.grpc.GrpcProductsResponse;
import ru.pet.project.shulzhenko.online.store.common.core.dto.request.OrderItemsDto;
import ru.pet.project.shulzhenko.online.store.common.core.exception.ProductException;
import ru.pet.project.shulzhenko.online.store.common.core.util.ErrorType;
import ru.pet.project.shulzhenko.online.store.common.core.util.LogType;
import ru.pet.project.shulzhenko.online.store.inventory.service.dto.request.ProductDtoRequest;
import ru.pet.project.shulzhenko.online.store.inventory.service.dto.response.ProductDtoResponse;
import ru.pet.project.shulzhenko.online.store.inventory.service.entity.Product;
import ru.pet.project.shulzhenko.online.store.inventory.service.mapper.ProductMapper;
import ru.pet.project.shulzhenko.online.store.inventory.service.repository.ProductRepository;
import ru.pet.project.shulzhenko.online.store.inventory.service.service.ProductService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Сервисный слой по работе с продуктами
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    /**
     * Метод получения всех продуктов
     * @return список всех продуктов
     */
    @Override
    public List<ProductDtoResponse> getAllProducts() {
        log.info(LogType.GETTING_ALL_PRODUCTS.getMessage());
        return productRepository.findAll()
                .stream()
                .map(productMapper::toDto)
                .toList();
    }

    /**
     * Метод получения продукта по id
     * @param id id продукта
     * @return продукт
     */
    @Override
    public ProductDtoResponse getProductById(UUID id) {
        log.info(LogType.GETTING_PRODUCT_BY_UUID.getMessage(), id);
        return productRepository.findById(id)
                .map(productMapper::toDto)
                .orElseThrow(() -> new ProductException(ErrorType.NO_SUCH_PRODUCT_BY_UUID, id));
    }

    /**
     * Метод создания продукта
     * @param dto данные продукта
     * @return созданный продукт
     */
    @Override
    @Transactional
    public ProductDtoResponse createProduct(ProductDtoRequest dto) {
        log.info(LogType.CREATING_PRODUCT.getMessage(), dto.getName());
        Product product = productMapper.toEntity(dto);
        productRepository.save(product);
        return productMapper.toDto(product);
    }

    /**
     * Метод удаления продукта по id
     * @param id id продукта
     */
    @Override
    @Transactional
    public void deleteProductById(UUID id) {
        log.info(LogType.DELETING_PRODUCT_BY_UUID.getMessage(), id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductException(ErrorType.NO_SUCH_PRODUCT_BY_UUID, id));
        productRepository.delete(product);
    }

    @Override
    @Transactional
    public void writeOffReservedProductsByIds(List<OrderItemsDto> itemsDto) {
        Map<UUID, Product> productMap = getProductMapByIds(itemsDto);
        itemsDto.forEach(item -> {
            Product product = productMap.get(item.getProductId());
            product.setQuantity(product.getQuantity() - item.getQuantity());
            product.setReserved(product.getReserved() - item.getQuantity());
        });
        productRepository.saveAll(productMap.values());
    }

    /**
     * Метод для возврата списанных продуктов
     * @param itemsDto список продуктов, которые нужно вернуть
     */
    @Override
    @Transactional
    public void compensationReserved(List<OrderItemsDto> itemsDto) {
        Map<UUID, Product> productMap = getProductMapByIds(itemsDto);
        itemsDto.forEach(item -> {
            Product product = productMap.get(item.getProductId());
            product.setReserved(product.getReserved() - item.getQuantity());
        });
        productRepository.saveAll(productMap.values());
    }

    @Override
    @Transactional
    public GrpcProductsResponse reserveProducts(GrpcProductsRequest request) {
        List<UUID> uuids = request.getProductsList()
                .stream()
                .map(productItem -> UUID.fromString(productItem.getProductId()))
                .toList();
        List<Product> productsFromDB = productRepository.findAllById(uuids);
        Map<UUID, Product> productMap = productsFromDB
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));
        List<Product> modifiedProducts = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        for (var productItem : request.getProductsList()) {
            UUID uuid = UUID.fromString(productItem.getProductId());
            int requiredQuantity = productItem.getQuantity();
            Product product = productMap.get(uuid);
            if (product == null) {
                String error = "Product not found: " + uuid;
                errors.add(error);
                continue;
            }
            int remains = product.getQuantity() - product.getReserved();
            if (remains < requiredQuantity) {
                String error = String.format(
                        "Недостаточно товара %s. Требуется: %d, доступно: %d",
                        uuid, requiredQuantity, remains
                );
                errors.add(error);
                log.error(LogType.NOT_ENOUGH_PRODUCT.getMessage(), uuid, requiredQuantity, remains);
                continue;
            }
            log.info("сохраняем кол-во забронированного товара");
            product.setReserved(product.getReserved() + requiredQuantity);
            log.info("кол-во забронированного товара: {}", product.getReserved());
            modifiedProducts.add(product);
        }

        // Если есть ошибки - откатываем транзакцию и отправляем ошибку с деталями
        if (!errors.isEmpty()) {
            throw Status.FAILED_PRECONDITION
                    .withDescription(String.join("; ", errors))
                    .asRuntimeException();
        }

        // Только если ошибок нет - сохраняем и отправляем успешный ответ
        log.info(LogType.GETTING_PRODUCTS_FROM_REPOSITORY.getMessage());
        if (!modifiedProducts.isEmpty()) {
            productRepository.saveAll(modifiedProducts);
            log.info("Successfully reserved {} productsFromDB", modifiedProducts.size());
        }

        return  GrpcProductsResponse.newBuilder()
                .addAllProducts(modifiedProducts.stream()
                        .map(product -> GrpcProduct.newBuilder()
                                .setProductId(product.getId().toString())
                                .setName(product.getName())
                                .setQuantity(product.getQuantity())
                                .setReserved(product.getReserved())
                                .setPrice(product.getPrice().doubleValue())
                                .setSale(product.getSale().doubleValue())
                                .build()
                        ).toList()
                ).build();
    }

    /**
     * Метод для получения продуктов по id и формирования мапы id к продукту
     * @param itemsDto список продуктов
     * @return мапа id к продукту
     */
    private Map<UUID, Product> getProductMapByIds(List<OrderItemsDto> itemsDto) {
        if (itemsDto == null || itemsDto.isEmpty()) {
            throw new ProductException(ErrorType.NO_SUCH_PRODUCTS_BY_UUIDS);
        }
        List<UUID> uuids = itemsDto.stream().map(OrderItemsDto::getProductId).toList();
        Map<UUID, Product> productMap = productRepository
                .findAllById(uuids)
                .stream()
                .collect(Collectors.toMap(
                        Product::getId,
                        Function.identity()
                ));
        if (productMap.size() != itemsDto.size()) {
            throw new ProductException(ErrorType.NO_SUCH_PRODUCTS_BY_UUIDS);
        }
        return productMap;
    }
}