package com.whs.securecoding.admin.dto;

import com.whs.securecoding.user.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(@NotNull UserStatus status) {
}
