package com.shopverse.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank(message = "SKU is required") @Size(max = 100) String sku,

        @NotBlank(message = "Product name is required") @Size(max = 200) String name,

        @Size(max = 3000) String description,

        @NotBlank(message = "Brand is required") @Size(max = 100) String brand,

        @NotNull(message = "Price is required") @DecimalMin(value = "0.01", message = "Price must be greater than zero") @Digits(integer = 10, fraction = 2) BigDecimal price,

        @Size(max = 2000) String imageUrl,

        @NotNull(message = "Category ID is required") @Positive Long categoryId

) {
}