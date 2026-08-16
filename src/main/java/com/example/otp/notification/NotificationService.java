package com.example.otp.notification;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final Map<String, NotificationChannel> channels;

    public NotificationService(List<NotificationChannel> channelList) {
        this.channels = channelList.stream()
                .collect(Collectors.toMap(NotificationChannel::name, Function.identity()));
    }

    public void send(String channelName, String destination, String code) {
        NotificationChannel channel = channels.get(channelName.toUpperCase());
        if (channel == null) {
            throw new IllegalArgumentException("Unknown channel: " + channelName);
        }
        channel.send(destination, code);
    }

    public void sendToAll(String destination, String code) {
        channels.values().forEach(ch -> ch.send(destination, code));
    }
}
