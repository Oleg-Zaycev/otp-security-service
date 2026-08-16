package com.example.otp.service;

import com.example.otp.dto.OtpGenerateRequest;
import com.example.otp.dto.OtpValidateRequest;
import com.example.otp.model.OtpCode;
import com.example.otp.model.OtpConfig;
import com.example.otp.notification.NotificationService;
import com.example.otp.repo.OtpCodeRepo;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class OtpService {

    private final OtpCodeRepo codeRepo;
    private final ConfigService configService;
    private final NotificationService notificationService;
    private final SecureRandom random = new SecureRandom();

    public OtpService(OtpCodeRepo codeRepo, ConfigService configService,
                      NotificationService notificationService) {
        this.codeRepo = codeRepo;
        this.configService = configService;
        this.notificationService = notificationService;
    }

    public String generate(int userId, OtpGenerateRequest request) {
        OtpConfig config = configService.get();

        String code = generateCode(config.codeLength());

        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(config.expirationSeconds());
        codeRepo.save(userId, request.operationId(), code, expiresAt);

        notificationService.send(request.channel(), request.destination(), code);

        return code;
    }

    public boolean validate(int userId, OtpValidateRequest request) {
        OtpCode otp = codeRepo.findActive(userId, request.operationId())
                .orElseThrow(() -> new IllegalArgumentException("Active OTP not found for this operation"));

        if (otp.isExpired()) {
            throw new IllegalStateException("OTP has expired");
        }
        if (!otp.code().equals(request.code())) {
            throw new IllegalArgumentException("Invalid code");
        }
        codeRepo.markUsed(otp.id());
        return true;
    }

    private String generateCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
