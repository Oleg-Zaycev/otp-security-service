package com.example.otp.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

@Component
public class FileChannel implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(FileChannel.class);

    private final Path path;

    public FileChannel(@Value("${notify.file.path}") String path) {
        this.path = Path.of(path);
    }

    @Override
    public String name() {
        return "FILE";
    }

    @Override
    public void send(String destination, String code) {
        String line = LocalDateTime.now() + " | code=" + code + "\n";
        try {
            Files.writeString(path, line,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            log.info("OTP written to file {}", path.toAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to write OTP to file", e);
        }
    }
}
