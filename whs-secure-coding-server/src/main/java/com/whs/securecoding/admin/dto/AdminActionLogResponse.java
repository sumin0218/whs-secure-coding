package com.whs.securecoding.admin.dto;

import java.time.Instant;

public record AdminActionLogResponse(
        Long id,
        Long adminId,
        String actionType,
        String targetType,
        Long targetId,
        String detail,
        Instant createdAt
) {
}
