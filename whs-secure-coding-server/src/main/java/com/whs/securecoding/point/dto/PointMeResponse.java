package com.whs.securecoding.point.dto;

import org.springframework.data.domain.Page;

public record PointMeResponse(int balance, Page<PointTransactionResponse> transactions) {
}
