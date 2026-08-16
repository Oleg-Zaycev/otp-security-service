package com.example.otp.model;

import java.time.LocalDateTime;

public record OtpCode(Integer id, Integer userId, String operationId, String code,
                      String status, LocalDateTime createdAt, LocalDateTime expiresAt) {

    public boolean isExpired() {
        return expiresAt.isBefore(LocalDateTime.now());
    }
}
