package com.whs.securecoding.user.dto;

import com.whs.securecoding.user.UserRole;
import com.whs.securecoding.user.UserStatus;

public record UserMeResponse(
        Long id,
        String username,
        String nickname,
        String bio,
        int points,
        UserRole role,
        UserStatus status
) {
}
