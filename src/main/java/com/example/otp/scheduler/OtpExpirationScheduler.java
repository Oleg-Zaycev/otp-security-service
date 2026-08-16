package com.example.otp.scheduler;

import com.example.otp.repo.OtpCodeRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OtpExpirationScheduler {

    private static final Logger log = LoggerFactory.getLogger(OtpExpirationScheduler.class);

    private final OtpCodeRepo codeRepo;

    public OtpExpirationScheduler(OtpCodeRepo codeRepo) {
        this.codeRepo = codeRepo;
    }

    @Scheduled(fixedRate = 60_000)
    public void expireOutdated() {
        int affected = codeRepo.expireOutdated();
        if (affected > 0) {
            log.info("Marked {} OTP codes as EXPIRED", affected);
        }
    }
}
