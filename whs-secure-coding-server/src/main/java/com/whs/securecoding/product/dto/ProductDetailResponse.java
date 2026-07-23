package com.whs.securecoding.product.dto;

import com.whs.securecoding.product.ProductStatus;
import java.time.Instant;

public record ProductDetailResponse(
        Long id,
        String name,
        int price,
        String description,
        String imageUrl,
        Long sellerId,
        ProductStatus status,
        Instant createdAt
) {
}
