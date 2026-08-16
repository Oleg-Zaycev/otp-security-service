package com.example.otp.dto;

import jakarta.validation.constraints.NotBlank;

public record OtpValidateRequest(
        @NotBlank String operationId,
        @NotBlank String code) {
}
