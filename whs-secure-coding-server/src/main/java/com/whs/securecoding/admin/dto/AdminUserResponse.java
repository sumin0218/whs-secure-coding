package com.whs.securecoding.admin.dto;

import com.whs.securecoding.user.UserRole;
import com.whs.securecoding.user.UserStatus;
import java.time.Instant;

public record AdminUserResponse(
        Long id,
        String username,
        String nickname,
        int points,
        UserRole role,
        UserStatus status,
        Instant createdAt
) {
}
