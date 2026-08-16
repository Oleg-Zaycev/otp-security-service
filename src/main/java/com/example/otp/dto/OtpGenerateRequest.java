package com.example.otp.dto;

import jakarta.validation.constraints.NotBlank;

public record OtpGenerateRequest(
        @NotBlank String operationId,
        @NotBlank String channel,
        String destination) {
}
