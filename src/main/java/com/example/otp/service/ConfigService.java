package com.example.otp.service;

import com.example.otp.model.OtpConfig;
import com.example.otp.repo.OtpConfigRepo;
import org.springframework.stereotype.Service;

@Service
public class ConfigService {

    private final OtpConfigRepo configRepo;

    public ConfigService(OtpConfigRepo configRepo) {
        this.configRepo = configRepo;
    }

    public OtpConfig get() {
        return configRepo.get();
    }

    public void update(int codeLength, int expirationSeconds) {
        configRepo.update(codeLength, expirationSeconds);
    }
}
