package com.example.otp.service;

import com.example.otp.dto.LoginRequest;
import com.example.otp.dto.LoginResponse;
import com.example.otp.dto.RegisterRequest;
import com.example.otp.model.User;
import com.example.otp.repo.UserRepo;
import com.example.otp.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepo userRepo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepo userRepo, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    public void register(RegisterRequest request) {
        if (userRepo.existsByLogin(request.login())) {
            throw new IllegalStateException("Login already taken");
        }
        String role = (request.role() != null && request.role().equalsIgnoreCase("ADMIN"))
                ? "ADMIN" : "USER";

        if (role.equals("ADMIN") && userRepo.adminExists()) {
            throw new IllegalStateException("Admin already exists");
        }
        userRepo.save(request.login(), encoder.encode(request.password()), role);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepo.findByLogin(request.login())
                .orElseThrow(() -> new IllegalArgumentException("Invalid login or password"));

        if (!encoder.matches(request.password(), user.passwordHash())) {
            throw new IllegalArgumentException("Invalid login or password");
        }
        String token = jwtUtil.generate(user.id(), user.login(), user.role());
        return new LoginResponse(token);
    }
}
