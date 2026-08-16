package com.example.otp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 10, max = 30) String login,
        @NotBlank @Size(min = 6, max = 100) String password,
        String role) {
}
