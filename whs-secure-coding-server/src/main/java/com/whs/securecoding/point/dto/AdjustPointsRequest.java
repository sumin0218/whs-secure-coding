package com.whs.securecoding.point.dto;

import jakarta.validation.constraints.Positive;

public record AdjustPointsRequest(@Positive int amount) {
}
