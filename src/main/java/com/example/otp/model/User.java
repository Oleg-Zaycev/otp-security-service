package com.example.otp.model;

public record User(Integer id, String login, String passwordHash, String role) {
}
