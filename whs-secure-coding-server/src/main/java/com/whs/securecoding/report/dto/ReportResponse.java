package com.whs.securecoding.report.dto;

import com.whs.securecoding.report.ReportTargetType;
import java.time.Instant;

public record ReportResponse(
        Long id,
        Long reporterId,
        ReportTargetType targetType,
        Long targetId,
        String reason,
        boolean handled,
        Instant createdAt
) {
}
