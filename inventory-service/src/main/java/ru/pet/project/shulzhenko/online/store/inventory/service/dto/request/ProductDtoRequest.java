package ru.pet.project.shulzhenko.online.store.inventory.service.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ProductDtoRequest {

    /**
     * Имя продукта не может быть пустым и должно быть от 5 до 50 символов
     */
    @NotBlank
    @Size(min = 5, max = 50)
    @Schema(description = "Имя продукта", example = "Подушка пердушка")
    private String name;

    /**
     * Количество продукта не может быть меньше 1 и больше 10000
     */
    @NotNull
    @Min(1)
    @Max(10000)
    @Schema(description = "Количество продукта", example = "23")
    private int quantity;

    /**
     * Цена продукта не может быть null и должно быть не меньше 1 и не больше 10000
     */
    @NotNull
    @Min(1)
    @Max(10000)
    @Schema(description = "Цена продукта", example = "396.98")
    private BigDecimal price;

    /**
     * Скидка продукта не может быть меньше 1 и больше 100, и может быть null
     */
    @Min(1)
    @Max(100)
    @Schema(description = "Скидка продукта", example = "15")
    private BigDecimal sale;
}