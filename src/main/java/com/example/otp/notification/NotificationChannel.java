package com.example.otp.notification;

public interface NotificationChannel {

    String name();

    void send(String destination, String code);
}
