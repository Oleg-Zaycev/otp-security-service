package com.example.otp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record ConfigUpdateRequest(
        @Min(4) @Max(10) int codeLength,
        @Min(60) @Max(3600) int expirationSeconds) {
}
