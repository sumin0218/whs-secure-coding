package com.whs.securecoding.point.dto;

import com.whs.securecoding.point.PointTransactionType;
import java.time.Instant;

public record PointTransactionResponse(
        Long id,
        PointTransactionType type,
        Long fromUserId,
        Long toUserId,
        int amount,
        int balanceAfter,
        Instant createdAt
) {
}
