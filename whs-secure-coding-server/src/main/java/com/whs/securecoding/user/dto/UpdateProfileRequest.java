package com.whs.securecoding.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(@Size(max = 500) String bio) {
}
