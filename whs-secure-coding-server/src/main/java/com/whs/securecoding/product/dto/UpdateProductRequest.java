package com.whs.securecoding.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateProductRequest(
        @NotBlank @Size(max = 100) String name,
        @Positive int price,
        @Size(max = 2000) String description,
        @Size(max = 500) String imageUrl
) {
}
