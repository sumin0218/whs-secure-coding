package com.whs.securecoding.admin.dto;

import com.whs.securecoding.product.ProductStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateProductStatusRequest(@NotNull ProductStatus status) {
}
