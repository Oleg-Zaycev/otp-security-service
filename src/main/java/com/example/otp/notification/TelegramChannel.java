package com.example.otp.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class TelegramChannel implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(TelegramChannel.class);

    @Value("${notify.telegram.api-url}")
    private String apiUrl;

    @Value("${notify.telegram.bot-token}")
    private String botToken;

    @Override
    public String name() {
        return "TELEGRAM";
    }

    @Override
    public void send(String destination, String code) {
        try {
            String url = apiUrl + "/bot" + botToken + "/sendMessage";
            String body = "chat_id=" + destination + "&text=Your OTP code: " + code;

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                log.info("OTP Telegram sent to chat {}", destination);
            } else {
                log.error("Telegram API error: {} {}", response.statusCode(), response.body());
            }
        } catch (Exception e) {
            log.error("Failed to send Telegram to {}: {}", destination, e.getMessage());
        }
    }
}
