package ru.pet.project.shulzhenko.online.store.inventory.service.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.pet.project.shulzhenko.online.store.inventory.service.mapper.ProductMapper;
import ru.pet.project.shulzhenko.online.store.inventory.service.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductServiceImpl — unit тесты")
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    @BeforeEach
    void beforeEach() {

    }

    @Nested
    @DisplayName("getAllProducts()")
    class GetAllProducts {

    }

    @Nested
    @DisplayName("getProductById()")
    class GetProductById {

    }

    @Nested
    @DisplayName("createProduct()")
    class CreateProduct {

    }

    @Nested
    @DisplayName("deleteProductById()")
    class DeleteProductById {

    }

    @Nested
    @DisplayName("writeOffReservedProductsByIds()")
    class WriteOffReservedProductsByIds {

    }

    @Nested
    @DisplayName("compensationReserved()")
    class CompensationReserved {

    }

    @Nested
    @DisplayName("reserveProducts()")
    class ReserveProducts {

    }

    @Nested
    @DisplayName("getProductMapByIds()")
    class GetProductMapByIds {

    }
}